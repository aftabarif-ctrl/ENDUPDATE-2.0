package dev.voidguillotine;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A crystal that marks the ground, erupts after its delay, then sinks. */
public class VoidSpikeEntity extends VoidEntity {
	private static final EntityDataAccessor<Integer> DELAY = SynchedEntityData.defineId(VoidSpikeEntity.class, EntityDataSerializers.INT);

	private LivingEntity owner;
	private float damage;

	public VoidSpikeEntity(EntityType<? extends VoidSpikeEntity> type, Level level) {
		super(type, level);
	}

	/** Places a spike on the floor near {@code at}; does nothing over open void. */
	public static void spawn(ServerLevel level, LivingEntity owner, Vec3 at, int delay, float damage) {
		BlockPos pos = BlockPos.containing(at.x, at.y + 1, at.z);
		for (int i = 0; i < 5; i++, pos = pos.below()) {
			if (level.getBlockState(pos).isAir() && !level.getBlockState(pos.below()).isAir()) {
				VoidSpikeEntity spike = new VoidSpikeEntity(ModContent.SPIKE_ENTITY, level);
				spike.owner = owner;
				spike.damage = damage;
				spike.entityData.set(DELAY, delay);
				spike.setPos(at.x, pos.getY(), at.z);
				level.addFreshEntity(spike);
				return;
			}
		}
	}

	public int delay() {
		return this.entityData.get(DELAY);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		builder.define(DELAY, 10);
	}

	@Override
	public void tick() {
		super.tick();
		if (!(level() instanceof ServerLevel level)) return;
		int t = tickCount - delay();
		if (t < -2 && tickCount % 4 == 0) Combat.particles(level, ModContent.RUNE, position().add(0, 0.15, 0), 2, 0.25, 0);
		if (t == 0) {
			Combat.sound(level, position(), ModContent.SPIKE, 0.8F, 0.9F + random.nextFloat() * 0.3F);
			Combat.particles(level, ModContent.SPARK, position().add(0, 0.6, 0), 10, 0.3, 0.2);
		}
		if (t == 2 && owner != null) {
			for (LivingEntity v : Combat.around(level, owner, position().add(0, 0.9, 0), 1.0)) {
				if (Combat.hurt(level, v, Combat.source(level, Combat.SPIKE, this, owner), damage)) {
					v.setDeltaMovement(v.getDeltaMovement().add(0, 0.55, 0));
					v.hurtMarked = true;
				}
			}
		}
		if (t > 18) discard();
	}
}
