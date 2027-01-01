package dev.voidguillotine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Void Executioner: three phases, eight attacks, every one with a readable wind-up. */
public class ExecutionerEntity extends VoidBoss {
	public static final int COMBO = 1, DASH = 2, SLAM = 3, CAST = 4, BLINK = 5, SPIKES = 6, SINGULARITY = 7, ROAR = 8;
	private static final int[] LENGTH = {0, 54, 34, 46, 40, 36, 44, 52, 70, 120, 80};

	private int phase = 1;
	private int last;
	private int stuck;
	private Vec3 aim = Vec3.ZERO;
	private boolean dashHit;
	private Vec3 ringCenter;
	private int ringTicks;

	public ExecutionerEntity(EntityType<? extends ExecutionerEntity> type, Level level) {
		super(type, level, BossEvent.BossBarOverlay.NOTCHED_6);
		this.xpReward = 1200;
	}

	public static AttributeSupplier.Builder attributes() {
		return Monster.createMonsterAttributes()
				.add(Attributes.MAX_HEALTH, 600.0)
				.add(Attributes.ARMOR, 12.0)
				.add(Attributes.ARMOR_TOUGHNESS, 4.0)
				.add(Attributes.ATTACK_DAMAGE, 10.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
				.add(Attributes.MOVEMENT_SPEED, 0.3)
				.add(Attributes.STEP_HEIGHT, 1.5)
				.add(Attributes.FOLLOW_RANGE, 48.0);
	}

	public int phase() {
		return getHealth() > getMaxHealth() * 0.66F ? 1 : getHealth() > getMaxHealth() * 0.33F ? 2 : 3;
	}

	public void beginSummon() {
		play(SPAWN);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (anim() == ROAR && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
		return super.hurtServer(level, source, amount);
	}

	@Override
	protected void onReset() {
		super.onReset();
		phase = 1;
		bossBar.setName(getDisplayName());
		bossBar.setColor(BossEvent.BossBarColor.PURPLE);
	}

	@Override
	protected int deathLength() {
		return LENGTH[DEATH];
	}

	@Override
	protected void serverTick(ServerLevel level, LivingEntity target) {
		tickRing(level);
		if (anim() == SPAWN) {
			tickSpawn(level);
			return;
		}
		if (phase() > phase && anim() != ROAR) {
			phase = phase();
			getNavigation().stop();
			play(ROAR);
		}
		if (phase == 3 && tickCount % 3 == 0) {
			Combat.particles(level, ModContent.SPARK, position().add(0, 2.2, 0), 4, 0.9, 0.05);
		}
		int anim = anim();
		if (anim != IDLE) {
			getNavigation().stop();
			attack(level, target, anim, animTicks);
			if (animTicks >= LENGTH[anim]) {
				play(IDLE);
				cooldown = phase == 1 ? 26 : phase == 2 ? 16 : 6;
			}
			return;
		}
		if (target == null) {
			getNavigation().stop();
			return;
		}

		face(target);
		double distance = distanceTo(target);
		getNavigation().moveTo(target, phase == 3 ? 1.35 : 1.05);
		stuck = distance > 18 || Math.abs(target.getY() - getY()) > 5 ? stuck + 1 : 0;
		if (stuck > 70) {
			stuck = 0;
			start(level, target, BLINK);
		} else if (--cooldown <= 0) {
			start(level, target, choose(distance));
		}

		// Enraged: void bolts rain on the arena while he hunts.
		if (phase == 3 && tickCount % 25 == 0) {
			Vec3 above = target.position().add(random.nextInt(9) - 4, 10, random.nextInt(9) - 4);
			level.addFreshEntity(VoidBoltEntity.create(level, this, above, new Vec3(0, -0.6, 0), 7.0F));
		}
	}

	private int choose(double distance) {
		int[] pool = distance < 6
				? new int[][] {{COMBO, COMBO, SLAM, DASH}, {COMBO, COMBO, SLAM, BLINK, SPIKES}, {COMBO, SLAM, BLINK, SPIKES, SINGULARITY}}[phase - 1]
				: new int[][] {{DASH, DASH, CAST}, {DASH, CAST, BLINK, SPIKES}, {DASH, CAST, BLINK, SPIKES, SINGULARITY}}[phase - 1];
		int pick = pool[random.nextInt(pool.length)];
		if (pick == last) pick = pool[random.nextInt(pool.length)];
		return last = pick;
	}

	private void start(ServerLevel level, LivingEntity target, int attack) {
		play(attack);
		face(target);
		aim = forward();
		dashHit = false;
		Combat.sound(level, position(), ModContent.HUM, 2.0F, 1.7F);
	}

	private void attack(ServerLevel level, LivingEntity target, int anim, int t) {
		switch (anim) {
			case COMBO -> {
				if (target != null && (t < 12 || (t > 18 && t < 24) || (t > 29 && t < 37))) face(target);
				if (t == 11 || t == 23 || t == 37) lunge(target, 0.7);
				if (t == 14 || t == 26) cleave(level, 5.5, 0.2, 11.0F, 0.6);
				if (t == 42) {
					cleave(level, 6.0, 0.6, 16.0F, 1.2);
					shockwave(level, position().add(forward().scale(3)), 5);
				}
			}
			case DASH -> {
				if (t < 12) {
					if (target != null) {
						face(target);
						aim = forward();
					}
					for (int d = 2; d <= 12; d += 2) {
						Combat.particles(level, ModContent.RUNE, position().add(aim.scale(d)).add(0, 0.2, 0), 1, 0.1, 0);
					}
				} else if (t == 14) {
					Combat.sound(level, position(), ModContent.DASH, 2.5F, 0.7F);
				} else if (t > 14 && t <= 23) {
					setDeltaMovement(aim.x * 1.45, getDeltaMovement().y, aim.z * 1.45);
					hurtMarked = true;
					Combat.particles(level, ModContent.SPARK, position().add(0, 1.5, 0), 12, 0.6, 0.02);
					if (!dashHit) {
						for (LivingEntity v : Combat.around(level, this, position().add(0, 1.2, 0), 2.4)) {
							if (v.hurtServer(level, level.damageSources().mobAttack(this), 15.0F)) {
								Combat.knock(v, position(), 1.1, 0.5);
								dashHit = true;
							}
						}
					}
				} else if (t == 24) {
					setDeltaMovement(Vec3.ZERO);
				}
			}
			case SLAM -> {
				if (t % 4 == 0 && t < 24) Combat.ring(level, ModContent.RUNE, position(), 7);
				if (t == 25) {
					shockwave(level, position(), 7);
					// Phase two onwards the ground answers with a second wave.
					if (phase >= 2) Combat.sound(level, position(), ModContent.HUM, 2.0F, 2.0F);
				}
				if (t == 38 && phase >= 2) shockwave(level, position(), 7);
			}
			case CAST -> {
				if (target == null) return;
				face(target);
				int shots = 1 + phase * 2;
				if (t >= 18 && t < 18 + shots * 2 && t % 2 == 0) {
					Vec3 from = position().add(0, 4.2, 0);
					Vec3 spread = new Vec3(random.nextGaussian(), random.nextGaussian() * 0.5, random.nextGaussian()).scale(0.25);
					Vec3 velocity = target.getEyePosition().subtract(from).normalize().add(spread).scale(0.75);
					VoidBoltEntity bolt = VoidBoltEntity.create(level, this, from, velocity, 8.0F);
					bolt.homeOn(target, 0.05);
					level.addFreshEntity(bolt);
					Combat.sound(level, from, ModContent.ORB, 2.0F, 1.0F);
				}
			}
			case BLINK -> {
				if (target == null) return;
				if (t == 10) Combat.particles(level, ParticleTypes.REVERSE_PORTAL, position().add(0, 2, 0), 80, 0.8, 0.1);
				if (t == 15) {
					Vec3 behind = target.position().subtract(target.getLookAngle().multiply(1, 0, 1).normalize().scale(3.0));
					boolean solid = !level.getBlockState(BlockPos.containing(behind.x, behind.y - 1, behind.z)).isAir();
					blinkTo(level, solid ? behind : target.position());
					face(target);
				}
				if (t == 27) cleave(level, 5.5, 0.0, 14.0F, 0.9);
			}
			case SPIKES -> {
				if (t != 17 || target == null) return;
				face(target);
				Vec3 dir = forward();
				int lines = phase == 3 ? 5 : 3;
				for (int line = 0; line < lines; line++) {
					Vec3 d = dir.yRot((line - lines / 2) * 0.38F);
					for (int i = 1; i <= 12; i++) {
						VoidSpikeEntity.spawn(level, this, position().add(d.scale(1.4 * i + 0.6)), i * 2, 10.0F);
					}
				}
				for (int i = 0; i < 8; i++) { // ring that traps whoever stands still
					double a = i * Math.PI / 4;
					VoidSpikeEntity.spawn(level, this, target.position().add(Math.cos(a) * 2.2, 0, Math.sin(a) * 2.2), 22, 10.0F);
				}
				VoidSpikeEntity.spawn(level, this, target.position(), 30, 12.0F);
			}
			case SINGULARITY -> {
				if (t == 38 && target != null) {
					level.addFreshEntity(SingularityEntity.create(level, this, target.position().add(0, 1.5, 0), Vec3.ZERO, 6.0F));
				}
			}
			case ROAR -> {
				if (t == 28) {
					Combat.sound(level, position(), ModContent.ROAR, 5.0F, phase == 3 ? 0.85F : 1.0F);
					Combat.ring(level, ModContent.SPARK, position(), 5);
					Combat.ring(level, ModContent.SPARK, position(), 9);
					for (LivingEntity v : Combat.around(level, this, position(), 10)) Combat.knock(v, position(), 1.6, 0.6);
					bossBar.setName(Component.translatable("entity.voidguillotine.void_executioner.phase" + phase));
					if (phase == 3) bossBar.setColor(BossEvent.BossBarColor.RED);
				}
				if (t == 45) {
					for (int i = 0; i < 16; i++) {
						double a = i * Math.PI / 8;
						VoidSpikeEntity.spawn(level, this, position().add(Math.cos(a) * 8, 0, Math.sin(a) * 8), 10, 10.0F);
					}
				}
			}
			default -> { }
		}
	}

	private void lunge(LivingEntity target, double strength) {
		if (target == null || distanceTo(target) < 3) return;
		Vec3 f = forward();
		setDeltaMovement(f.x * strength, 0.1, f.z * strength);
		hurtMarked = true;
	}

	private void shockwave(ServerLevel level, Vec3 center, int radius) {
		ringCenter = center;
		ringTicks = radius * 2;
		Combat.sound(level, center, ModContent.SLAM, 3.0F, 1.0F);
		Combat.particles(level, ParticleTypes.EXPLOSION, center.add(0, 0.4, 0), 8, 1.2, 0);
	}

	/** The wave travels half a block per tick and can be jumped over. */
	private void tickRing(ServerLevel level) {
		if (ringTicks <= 0 || ringCenter == null) return;
		ringTicks--;
		int maxRadius = 8;
		double radius = Math.max(1.0, maxRadius - ringTicks * 0.5);
		Combat.ring(level, ModContent.SPARK, ringCenter, radius);
		for (LivingEntity v : Combat.around(level, this, ringCenter, radius + 1)) {
			double d = v.position().subtract(ringCenter).horizontalDistance();
			if (v.onGround() && Math.abs(d - radius) < 0.6 && v.hurtServer(level, level.damageSources().mobAttack(this), 10.0F)) {
				Combat.knock(v, ringCenter, 0.5, 0.75);
			}
		}
	}

	private void tickSpawn(ServerLevel level) {
		getNavigation().stop();
		if (animTicks % 3 == 0) {
			Combat.ring(level, ModContent.RUNE, position(), 1.0 + animTicks * 0.05);
			Combat.particles(level, ParticleTypes.REVERSE_PORTAL, position().add(0, 1.5, 0), 40, 1.0, 0.1);
		}
		if (animTicks == 62) {
			Combat.sound(level, position(), ModContent.ROAR, 5.0F, 1.0F);
			Combat.ring(level, ModContent.SPARK, position(), 6);
		}
		if (animTicks >= LENGTH[SPAWN]) play(IDLE);
	}
}
