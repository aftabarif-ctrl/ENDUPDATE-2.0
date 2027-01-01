package dev.voidguillotine;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A black hole: drifts, drags enemies in, then collapses. Used by the boss and the staff. */
public class SingularityEntity extends VoidEntity {
	public static final int LIFE = 80;
	private static final double RADIUS = 7.0;

	private LivingEntity owner;
	private Vec3 drift = Vec3.ZERO;
	private float burst;

	public SingularityEntity(EntityType<? extends SingularityEntity> type, Level level) {
		super(type, level);
	}

	public static SingularityEntity create(ServerLevel level, LivingEntity owner, Vec3 at, Vec3 drift, float burst) {
		SingularityEntity hole = new SingularityEntity(ModContent.SINGULARITY_ENTITY, level);
		hole.owner = owner;
		hole.drift = drift;
		hole.burst = burst * 2;
		hole.setPos(at.x, at.y, at.z);
		return hole;
	}

	@Override
	public void tick() {
		super.tick();
		if (!(level() instanceof ServerLevel level)) return;
		if (owner == null || !owner.isAlive() || owner.level() != level) {
			discard();
			return;
		}
		if (tickCount < 20) setPos(getX() + drift.x, getY() + drift.y, getZ() + drift.z);
		Vec3 c = position();
		if (tickCount % 10 == 1) Combat.sound(level, c, ModContent.SINGULARITY, 1.5F, 0.8F + tickCount * 0.008F);
		Combat.particles(level, ParticleTypes.REVERSE_PORTAL, c, 20, 1.5, 0.05);
		if (tickCount % 5 == 0) Combat.ring(level, ModContent.RUNE, c.add(0, -1.4, 0), RADIUS * (1.0 - (tickCount % 20) / 24.0));

		for (LivingEntity v : Combat.around(level, owner, c, RADIUS)) {
			if (v.getMaxHealth() >= 200) continue;
			Vec3 pull = c.subtract(v.position().add(0, v.getBbHeight() / 2, 0));
			double d = pull.length();
			if (d > 0.5) {
				v.setDeltaMovement(v.getDeltaMovement().scale(0.85).add(pull.normalize().scale(0.13)));
				v.hurtMarked = true;
			}
			if (d < 2.0 && tickCount % 10 == 0) Combat.hurt(level, v, Combat.source(level, Combat.SINGULARITY, this, owner), 3.0F);
		}
		if (tickCount >= LIFE) {
			for (LivingEntity v : Combat.around(level, owner, c, 4.0)) {
				Combat.hurt(level, v, Combat.source(level, Combat.SINGULARITY, this, owner), burst);
				Combat.knock(v, c, 1.0, 0.6);
			}
			Combat.particles(level, ParticleTypes.EXPLOSION_EMITTER, c, 1, 0, 0);
			Combat.particles(level, ModContent.SPARK, c, 80, 0.3, 0.6);
			Combat.sound(level, c, ModContent.SLAM, 2.0F, 1.4F);
			discard();
		}
	}
}
