package dev.voidguillotine;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Orb fired by bosses and the staff; drawn as a crystal shard when launched from Void Orbit. */
public class VoidBoltEntity extends VoidEntity {
	private static final EntityDataAccessor<Integer> SHARD = SynchedEntityData.defineId(VoidBoltEntity.class, EntityDataSerializers.INT);

	private LivingEntity owner;
	private LivingEntity target;
	private Vec3 velocity = Vec3.ZERO;
	private double homing;
	private float damage;

	public VoidBoltEntity(EntityType<? extends VoidBoltEntity> type, Level level) {
		super(type, level);
	}

	public static VoidBoltEntity create(ServerLevel level, LivingEntity owner, Vec3 from, Vec3 velocity, float damage) {
		VoidBoltEntity bolt = new VoidBoltEntity(ModContent.BOLT, level);
		bolt.owner = owner;
		bolt.velocity = velocity;
		bolt.damage = damage;
		bolt.setPos(from.x, from.y, from.z);
		return bolt;
	}

	public void homeOn(LivingEntity target, double strength) {
		this.target = target;
		this.homing = strength;
	}

	public void asShard() {
		this.entityData.set(SHARD, 1);
	}

	public boolean isShard() {
		return this.entityData.get(SHARD) == 1;
	}

	public LivingEntity owner() {
		return owner;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(SHARD, 0);
	}

	@Override
	public void tick() {
		super.tick();
		if (!(level() instanceof ServerLevel level)) return;
		if (owner == null || owner.isRemoved() || owner.level() != level || tickCount > 80) {
			discard();
			return;
		}
		if (target != null && target.isAlive() && tickCount < 40) {
			Vec3 wanted = target.position().add(0, target.getBbHeight() * 0.6, 0).subtract(position()).normalize();
			velocity = velocity.normalize().add(wanted.scale(homing)).normalize().scale(velocity.length());
		}
		Vec3 from = position();
		Vec3 to = from.add(velocity);
		HitResult wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		setPos(to.x, to.y, to.z);
		for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(0.5), e -> Combat.canHurt(owner, e))) {
			Combat.hurt(level, v, Combat.source(level, Combat.BOLT, this, owner), damage);
			burst(level);
			return;
		}
		if (wall.getType() != HitResult.Type.MISS) {
			burst(level);
		} else {
			Combat.particles(level, ModContent.SPARK, from, 2, 0.08, 0.01);
		}
	}

	private void burst(ServerLevel level) {
		Combat.particles(level, ModContent.SPARK, position(), 20, 0.2, 0.25);
		Combat.sound(level, position(), ModContent.IMPACT, 0.6F, 1.6F);
		discard();
	}
}
