package dev.voidguillotine;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The six shards around one player. A single entity follows the owner and the client draws the ring. */
public class OrbitEntity extends VoidEntity {
	public static final int SHARDS = 6;
	private static final int REGEN_TICKS = 100;
	private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(OrbitEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> MASK = SynchedEntityData.defineId(OrbitEntity.class, EntityDataSerializers.INT);

	private final Set<Integer> blocked = new HashSet<>();
	private int regen;
	private boolean restored;
	/** Game time of the last update, so putting the weapon away cannot skip the regeneration delay. */
	long lastSeen;

	public OrbitEntity(EntityType<? extends OrbitEntity> type, Level level) {
		super(type, level);
	}

	public static OrbitEntity create(ServerLevel level, Player owner) {
		OrbitEntity orbit = new OrbitEntity(ModContent.ORBIT_ENTITY, level);
		orbit.entityData.set(OWNER, owner.getId());
		orbit.setPos(owner.getX(), owner.getY(), owner.getZ());
		level.addFreshEntity(orbit);
		return orbit;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(OWNER, -1);
		builder.define(MASK, 0); // shards form one by one when the weapon is drawn
	}

	/** Carries shards over from an earlier ring, plus any that regrew while it was stowed. */
	void restore(OrbitEntity old, long now) {
		int mask = old.mask();
		long regrown = Math.max(0, now - old.lastSeen) / REGEN_TICKS;
		for (int i = 0; i < Math.min(regrown, SHARDS); i++) mask |= ~mask & -~mask;
		this.entityData.set(MASK, mask & ((1 << SHARDS) - 1));
		this.restored = true;
		this.lastSeen = now;
	}

	public int mask() {
		return this.entityData.get(MASK);
	}

	public int count() {
		return Integer.bitCount(mask());
	}

	/** Removes one shard and returns true, or false if none are left. */
	public boolean consume() {
		int mask = mask();
		if (mask == 0) return false;
		this.entityData.set(MASK, mask & (mask - 1));
		return true;
	}

	@Override
	public void tick() {
		super.tick();
		Entity entity = level().getEntity(this.entityData.get(OWNER));
		if (entity instanceof Player p) setPos(p.getX(), p.getY(), p.getZ());
		if (!(level() instanceof ServerLevel level)) return;

		if (!(entity instanceof Player owner) || !owner.isAlive() || owner.level() != level || owner.isSpectator()
				|| !(owner.getMainHandItem().is(ModContent.ORBIT) || owner.getOffhandItem().is(ModContent.ORBIT))) {
			discard();
			return;
		}
		lastSeen = level.getGameTime();
		int mask = mask();
		if (count() < SHARDS && ++regen >= (!restored && tickCount < 60 ? 6 : REGEN_TICKS)) {
			regen = 0;
			this.entityData.set(MASK, mask | (~mask & -~mask)); // lowest empty slot
			Combat.sound(level, position(), ModContent.REGEN, 0.5F, 0.8F + count() * 0.1F);
		}
		intercept(level, owner);
	}

	private void intercept(ServerLevel level, Player owner) {
		Vec3 heart = owner.position().add(0, 1.0, 0);
		for (Projectile p : level.getEntitiesOfClass(Projectile.class, owner.getBoundingBox().inflate(6.0))) {
			if (p.getOwner() == owner || blocked.contains(p.getId())) continue;
			Vec3 v = p.getDeltaMovement();
			Vec3 to = heart.subtract(p.position());
			if (v.lengthSqr() < 0.01 || v.dot(to) <= 0) continue;
			double t = Math.max(0, Math.min(1.5, to.dot(v) / v.lengthSqr()));
			if (p.position().add(v.scale(t)).distanceTo(heart) > 1.4) continue;
			if (!consume()) return;
			blocked.add(p.getId());
			deflect(level, p.position());
			// Throwables and fireballs are destroyed; arrows and tridents drop harmlessly so nothing is lost.
			if (p instanceof net.minecraft.world.entity.projectile.ItemSupplier) {
				p.discard();
			} else {
				p.setDeltaMovement(v.scale(-0.15));
				p.hurtMarked = true;
			}
		}
		for (VoidBoltEntity bolt : level.getEntitiesOfClass(VoidBoltEntity.class, owner.getBoundingBox().inflate(2.0), b -> b.owner() != owner)) {
			if (!consume()) return;
			deflect(level, bolt.position());
			bolt.discard();
		}
	}

	private void deflect(ServerLevel level, Vec3 at) {
		Combat.particles(level, ModContent.SPARK, at, 16, 0.2, 0.2);
		Combat.sound(level, at, ModContent.BLOCK_SHARD, 1.0F, 1.0F);
	}
}
