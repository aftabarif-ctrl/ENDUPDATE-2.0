package dev.voidguillotine;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** Common boss behaviour: synced animation state, boss bar, targeting, leashing and damage caps. */
public abstract class VoidBoss extends Monster {
	public static final int IDLE = 0, DEATH = 9, SPAWN = 10;

	private static final EntityDataAccessor<Integer> ANIM = SynchedEntityData.defineId(VoidBoss.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> SEQ = SynchedEntityData.defineId(VoidBoss.class, EntityDataSerializers.INT);

	/** Ticks since the current animation began. Counted separately on each side. */
	public int animTicks;
	private int lastSeq = -1;
	protected final ServerBossEvent bossBar;
	protected Vec3 home;
	protected int cooldown = 40;
	private int emptyTicks;

	protected VoidBoss(EntityType<? extends Monster> type, Level level, BossEvent.BossBarOverlay overlay) {
		super(type, level);
		this.bossBar = new ServerBossEvent(this.getUUID(), this.getDisplayName(), BossEvent.BossBarColor.PURPLE, overlay);
		this.setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(ANIM, IDLE);
		builder.define(SEQ, 0);
	}

	public int anim() {
		return this.entityData.get(ANIM);
	}

	public void play(int anim) {
		this.entityData.set(ANIM, anim);
		this.entityData.set(SEQ, this.entityData.get(SEQ) + 1);
		this.lastSeq = this.entityData.get(SEQ);
		this.animTicks = 0;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.entityData.get(SEQ) != lastSeq) {
			lastSeq = this.entityData.get(SEQ);
			animTicks = 0;
		} else {
			animTicks++;
		}
		if (!(level() instanceof ServerLevel level) || !isAlive()) return;

		if (home == null) {
			home = position();
		}
		if (getY() < home.y - 24) blinkTo(level, home);
		bossBar.setProgress(getHealth() / getMaxHealth());

		LivingEntity target = findTarget(level);
		setTarget(target);
		if (target == null) {
			if (++emptyTicks == 600) { // everyone left or died: reset the fight
				setHealth(getMaxHealth());
				blinkTo(level, home);
				onReset();
			}
		} else {
			emptyTicks = 0;
		}
		serverTick(level, target);
	}

	protected abstract void serverTick(ServerLevel level, LivingEntity target);

	protected void onReset() {
		play(IDLE);
		cooldown = 40;
	}

	private LivingEntity findTarget(ServerLevel level) {
		Player best = null;
		for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(40.0), x -> Combat.canHurt(this, x))) {
			if (best == null || distanceToSqr(p) < distanceToSqr(best)) best = p;
		}
		return best;
	}

	protected void face(LivingEntity target) {
		double dx = target.getX() - getX(), dz = target.getZ() - getZ();
		float yaw = (float) (Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
		setYRot(yaw);
		yBodyRot = yaw;
		yHeadRot = yaw;
	}

	protected Vec3 forward() {
		double r = Math.toRadians(yBodyRot);
		return new Vec3(-Math.sin(r), 0, Math.cos(r));
	}

	protected void blinkTo(ServerLevel level, Vec3 to) {
		Combat.particles(level, ModContent.SPARK, position().add(0, 1.5, 0), 40, 0.6, 0.2);
		teleportTo(to.x, to.y, to.z);
		Combat.particles(level, ModContent.SPARK, to.add(0, 1.5, 0), 40, 0.6, 0.2);
		Combat.sound(level, to, ModContent.TELEPORT, 2.0F, 1.0F);
	}

	/** Hits everything in a cone in front of the boss. */
	protected void cleave(ServerLevel level, double range, double minDot, float damage, double knockback) {
		Vec3 forward = forward();
		for (LivingEntity victim : Combat.around(level, this, position().add(0, 1.2, 0), range)) {
			Vec3 to = victim.position().subtract(position()).multiply(1, 0, 1).normalize();
			if (to.dot(forward) < minDot) continue;
			if (victim.hurtServer(level, level.damageSources().mobAttack(this), damage)) Combat.knock(victim, position(), knockback, 0.35);
		}
		Vec3 front = position().add(forward.scale(2.5)).add(0, 1.4, 0);
		Combat.particles(level, net.minecraft.core.particles.ParticleTypes.SWEEP_ATTACK, front, 4, 1.0, 0);
		Combat.particles(level, ModContent.SPARK, front, 14, 1.0, 0.1);
		Combat.sound(level, position(), ModContent.SWEEP, 2.0F, 0.7F);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		// Commands such as /kill must always work.
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
		if (anim() == SPAWN) return false;
		// A cap keeps the fight from being skipped by a single burst.
		return super.hurtServer(level, source, Math.min(amount, 30.0F));
	}

	protected abstract int deathLength();

	@Override
	public void die(DamageSource source) {
		// Loot drops where the boss dies, so never let that be over open void.
		if (!level().isClientSide() && home != null && level().getBlockState(blockPosition().below(1)).isAir()
				&& level().getBlockState(blockPosition().below(3)).isAir()) {
			teleportTo(home.x, home.y, home.z);
		}
		super.die(source);
		if (!level().isClientSide()) {
			play(DEATH);
			getNavigation().stop();
		}
	}

	/** Replaces the vanilla 20-tick topple with a long scripted death. */
	@Override
	protected void tickDeath() {
		++this.deathTime;
		if (!(level() instanceof ServerLevel level)) return;
		Vec3 heart = position().add(0, getBbHeight() * 0.6, 0);
		if (deathTime % 4 == 0) {
			Combat.particles(level, ModContent.SPARK, heart, 10 + deathTime / 4, 0.8, 0.3);
			Combat.particles(level, net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL, heart, 30, 1.2, 0.1);
		}
		if (deathTime == 1) Combat.sound(level, heart, ModContent.DEATH, 4.0F, 1.0F);
		if (deathTime >= deathLength()) {
			Combat.particles(level, net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER, heart, 1, 0, 0);
			Combat.particles(level, ModContent.SPARK, heart, 200, 0.4, 0.9);
			Combat.sound(level, heart, ModContent.SLAM, 4.0F, 0.6F);
			remove(Entity.RemovalReason.KILLED);
		}
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		bossBar.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		bossBar.removePlayer(player);
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		bossBar.removeAllPlayers();
		super.remove(reason);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (home != null) {
			output.putDouble("HomeX", home.x);
			output.putDouble("HomeY", home.y);
			output.putDouble("HomeZ", home.z);
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		double y = input.getDoubleOr("HomeY", -1000);
		if (y > -999) home = new Vec3(input.getDoubleOr("HomeX", 0), y, input.getDoubleOr("HomeZ", 0));
		bossBar.setName(getDisplayName());
	}
}
