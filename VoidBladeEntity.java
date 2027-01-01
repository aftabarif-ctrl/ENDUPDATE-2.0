package dev.voidguillotine;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The thrown crescent: flies out, may pin one large mob, then homes back to its owner. */
public class VoidBladeEntity extends Entity implements ItemSupplier {
	private static final EntityDataAccessor<ItemStack> STACK =
			SynchedEntityData.defineId(VoidBladeEntity.class, EntityDataSerializers.ITEM_STACK);
	private static final ResourceKey<DamageType> DAMAGE =
			ResourceKey.create(Registries.DAMAGE_TYPE, VoidGuillotine.id("blade"));
	private static final float HIT_DAMAGE = 14.0F;
	private static final int PIN_TICKS = 14;

	private ServerPlayer owner;
	private Vec3 direction = Vec3.ZERO;
	private double range = 8.0;
	private double travelled;
	private boolean returning;
	private boolean overloaded;
	private boolean primary; // only the middle crescent returns the weapon to the hand
	private int riftLevel;
	private int riftTime;
	private boolean riftUsed;
	private LivingEntity pinned;
	private Vec3 pinPosition;
	private int pinTime;
	private final Set<Integer> alreadyHit = new HashSet<>();

	public VoidBladeEntity(EntityType<? extends VoidBladeEntity> type, Level level) {
		super(type, level);
		this.noPhysics = true;
	}

	public void launch(ServerPlayer player, boolean overload, int rift, float fan) {
		this.riftLevel = rift;
		this.owner = player;
		this.overloaded = overload;
		this.primary = fan == 0;
		this.range = overload ? 16.0 : 8.0;
		this.direction = player.getLookAngle().yRot(fan);
		this.setPos(player.getX(), player.getEyeY() - 0.45, player.getZ());

		ItemStack stack = new ItemStack(ModContent.CRESCENT);
		if (overload) stack.set(ModContent.OVERLOAD_UNTIL, Long.MAX_VALUE);
		this.entityData.set(STACK, stack);
	}

	@Override
	public ItemStack getItem() {
		return this.entityData.get(STACK);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(STACK, new ItemStack(ModContent.CRESCENT));
	}

	@Override
	public void tick() {
		super.tick();
		if (!(this.level() instanceof ServerLevel level)) return;

		if (owner == null || owner.isRemoved() || !owner.isAlive() || owner.level() != level || tickCount > 90) {
			this.discard();
			return;
		}

		if (pinned != null) {
			tickPinned(level);
		} else if (riftTime > 0) {
			tickRift(level);
		} else if (returning) {
			tickReturning(level);
		} else {
			tickOutward(level);
		}

		level.sendParticles(new DustParticleOptions(0x9B30FF, 1.3F), getX(), getY() + 0.25, getZ(), overloaded ? 8 : 3, 0.5, 0.1, 0.5, 0.0);
		if (overloaded) level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.25, getZ(), 1, 0.4, 0.1, 0.4, 0.02);
		if (tickCount % 4 == 0) level.playSound(null, getX(), getY(), getZ(), ModContent.THROW, SoundSource.PLAYERS, 0.25F, 1.8F);
	}

	private void tickOutward(ServerLevel level) {
		Vec3 from = position();
		Vec3 to = from.add(direction.scale(overloaded ? 2.0 : 1.4));
		HitResult wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		if (wall.getType() != HitResult.Type.MISS) {
			level.playSound(null, getX(), getY(), getZ(), ModContent.IMPACT, SoundSource.PLAYERS, 0.8F, 1.3F);
			level.sendParticles(ParticleTypes.CRIT, wall.getLocation().x, wall.getLocation().y, wall.getLocation().z, 20, 0.2, 0.2, 0.2, 0.3);
			startReturn();
			return;
		}
		setPos(to.x, to.y, to.z);
		travelled += from.distanceTo(to);
		damageAlong(level, from, to);
		if (pinned == null && travelled >= range) startReturn();
	}

	private void tickPinned(ServerLevel level) {
		if (--pinTime <= 0 || !pinned.isAlive() || pinned.level() != level) {
			pinned = null;
			startReturn();
			return;
		}
		pinned.teleportTo(pinPosition.x, pinPosition.y, pinPosition.z);
		pinned.setDeltaMovement(Vec3.ZERO);
		pinned.hurtMarked = true;
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, pinned.getX(), pinned.getY(0.5), pinned.getZ(), 6, 0.4, 0.4, 0.4, 0.05);
	}

	/** Event Horizon: the blade hovers at its turning point, drags enemies in, then implodes. */
	private void tickRift(ServerLevel level) {
		double radius = 2.0 + riftLevel;
		Vec3 center = position();
		DamageSource source = level.damageSources().source(DAMAGE, this, owner);
		riftTime--;
		level.sendParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z, 30, radius * 0.3, 0.3, radius * 0.3, 0.05);

		for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radius), e -> canHit(e))) {
			if (riftTime == 0) {
				victim.invulnerableTime = 0;
				victim.hurtServer(level, source, 4.0F * riftLevel);
			} else if (victim.getMaxHealth() < 200.0F) {
				Vec3 pull = center.subtract(victim.position());
				if (pull.length() > 0.6) {
					victim.setDeltaMovement(pull.normalize().scale(0.3));
					victim.hurtMarked = true;
				}
			}
		}
		if (riftTime == 0) {
			level.playSound(null, center.x, center.y, center.z, ModContent.IMPACT, SoundSource.PLAYERS, 1.4F, 0.6F);
			level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 3, 0.5, 0.2, 0.5, 0.0);
			startReturn();
		}
	}

	private void startReturn() {
		if (riftLevel > 0 && !riftUsed) {
			riftUsed = true;
			riftTime = 16;
			return;
		}
		returning = true;
		alreadyHit.clear(); // the return pass can cut again
	}

	private void tickReturning(ServerLevel level) {
		Vec3 target = new Vec3(owner.getX(), owner.getEyeY() - 0.45, owner.getZ());
		Vec3 from = position();
		Vec3 delta = target.subtract(from);
		double speed = overloaded ? 2.6 : 1.8;

		if (delta.length() <= speed) {
			damageAlong(level, from, target);
			level.playSound(null, owner.getX(), owner.getY(), owner.getZ(), ModContent.CATCH, SoundSource.PLAYERS, 0.9F, 1.0F);
			this.discard();
			return;
		}
		Vec3 to = from.add(delta.normalize().scale(speed));
		setPos(to.x, to.y, to.z);
		damageAlong(level, from, to);
	}

	private void damageAlong(ServerLevel level, Vec3 from, Vec3 to) {
		AABB sweep = new AABB(from, to).inflate(1.1, 0.7, 1.1);
		DamageSource source = level.damageSources().source(DAMAGE, this, owner);

		for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, sweep, e -> canHit(e))) {
			if (!alreadyHit.add(victim.getId())) continue;
			victim.invulnerableTime = 0;
			// Execution: badly wounded targets take double damage.
			boolean execute = victim.getHealth() <= victim.getMaxHealth() * 0.25F;
			if (!victim.hurtServer(level, source, execute ? HIT_DAMAGE * 2 : HIT_DAMAGE)) continue;
			if (execute) {
				Combat.particles(level, ModContent.SPARK, victim.position().add(0, 1, 0), 40, 0.2, 0.5);
				Combat.sound(level, victim.position(), ModContent.RUPTURE, 1.0F, 0.8F);
			}

			level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), ModContent.IMPACT, SoundSource.PLAYERS, 1.0F, 0.9F + random.nextFloat() * 0.2F);
			level.sendParticles(ParticleTypes.SWEEP_ATTACK, victim.getX(), victim.getY(0.6), victim.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
			level.sendParticles(ParticleTypes.PORTAL, victim.getX(), victim.getY(0.5), victim.getZ(), 20, 0.3, 0.4, 0.3, 0.8);

			boolean large = !(victim instanceof Player) && !(victim instanceof VoidBoss) && (victim.getBbWidth() >= 1.3F || victim.getMaxHealth() >= 40.0F);
			if (!returning && pinned == null && large && victim.isAlive()) {
				pinned = victim;
				pinPosition = victim.position();
				pinTime = PIN_TICKS;
				setPos(victim.getX(), victim.getY(0.5), victim.getZ());
			}
		}
	}

	private boolean canHit(LivingEntity e) {
		if (e == owner || !e.isAlive() || e.isSpectator() || e instanceof ArmorStand || owner.isAlliedTo(e)) return false;
		return !(e instanceof Player other) || owner.canHarmPlayer(other);
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		if (primary && owner != null && !level().isClientSide()) {
			for (int i = 0; i < owner.getInventory().getContainerSize(); i++) {
				ItemStack stack = owner.getInventory().getItem(i);
				if (stack.is(ModContent.GUILLOTINE) && stack.has(ModContent.AWAY_UNTIL)) {
					stack.remove(ModContent.AWAY_UNTIL);
					stack.set(ModContent.RETURNED_AT, level().getGameTime());
				}
			}
		}
		super.remove(reason);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		// Never saved.
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		// Never saved.
	}
}
