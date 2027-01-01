package dev.voidguillotine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Mini-boss of the Void Shrines: a floating construct with detached stone fists. */
public class RiftWardenEntity extends VoidBoss {
	public static final int PUNCH = 1, CLAP = 2, VOLLEY = 3;
	private static final int[] LENGTH = {0, 30, 40, 40, 0, 0, 0, 0, 0, 50, 40};

	public RiftWardenEntity(EntityType<? extends RiftWardenEntity> type, Level level) {
		super(type, level, BossEvent.BossBarOverlay.PROGRESS);
		this.xpReward = 150;
	}

	public static AttributeSupplier.Builder attributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 180.0)
				.add(Attributes.ARMOR, 8.0)
				.add(Attributes.ATTACK_DAMAGE, 8.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
				.add(Attributes.MOVEMENT_SPEED, 0.22)
				.add(Attributes.STEP_HEIGHT, 1.0)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected int deathLength() {
		return LENGTH[DEATH];
	}

	@Override
	protected void serverTick(ServerLevel level, LivingEntity target) {
		int anim = anim();
		if (anim == SPAWN) {
			if (animTicks >= LENGTH[SPAWN]) play(IDLE);
			return;
		}
		if (anim == IDLE) {
			if (target == null) {
				getNavigation().stop();
				return;
			}
			face(target);
			getNavigation().moveTo(target, 1.0);
			if (--cooldown <= 0) {
				double distance = distanceTo(target);
				play(distance > 7 ? VOLLEY : random.nextInt(3) == 0 ? CLAP : PUNCH);
				Combat.sound(level, position(), ModContent.HUM, 1.5F, 0.7F);
			}
			return;
		}
		getNavigation().stop();
		int t = animTicks;
		if (anim == PUNCH) {
			if (t < 11 && target != null) face(target);
			if (t == 15) cleave(level, 4.5, 0.35, 10.0F, 1.4);
		} else if (anim == CLAP) {
			if (t % 4 == 0 && t < 24) Combat.ring(level, ModContent.RUNE, position(), 5);
			if (t == 25) {
				for (LivingEntity v : Combat.around(level, this, position(), 5)) {
					if (v.onGround() && v.hurtServer(level, level.damageSources().mobAttack(this), 9.0F)) Combat.knock(v, position(), 0.9, 0.8);
				}
				Combat.ring(level, ModContent.SPARK, position(), 3);
				Combat.ring(level, ModContent.SPARK, position(), 5);
				Combat.sound(level, position(), ModContent.SLAM, 2.0F, 1.2F);
			}
		} else if (anim == VOLLEY && target != null && t >= 14 && t <= 30 && t % 4 == 2) {
			face(target);
			Vec3 from = position().add(0, 2.8, 0);
			level.addFreshEntity(VoidBoltEntity.create(level, this, from,
					target.getEyePosition().subtract(from).normalize().scale(0.8), 6.0F));
			Combat.sound(level, from, ModContent.ORB, 1.5F, 1.2F);
		}
		if (t >= LENGTH[anim]) {
			play(IDLE);
			cooldown = getHealth() < getMaxHealth() / 2 ? 14 : 30;
		}
	}
}
