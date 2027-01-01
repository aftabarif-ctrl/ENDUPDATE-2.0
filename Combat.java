package dev.voidguillotine;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Shared targeting, damage and effect helpers. Every attack in the mod goes through here. */
public final class Combat {
	public static final ResourceKey<DamageType> BOLT = key("void_bolt");
	public static final ResourceKey<DamageType> SPIKE = key("void_spike");
	public static final ResourceKey<DamageType> SINGULARITY = key("singularity");
	public static final ResourceKey<DamageType> RUPTURE = key("rupture");

	/** Void Mark stacks per victim, forgotten after a few seconds without a new hit. */
	private static final Map<UUID, int[]> MARKS = new HashMap<>();
	private static boolean chaining; // stops follow-up damage from re-triggering on-hit effects

	private static ResourceKey<DamageType> key(String name) {
		return ResourceKey.create(Registries.DAMAGE_TYPE, VoidGuillotine.id(name));
	}

	/** Bosses only ever hurt players; players never hurt themselves, allies or protected players. */
	public static boolean canHurt(LivingEntity attacker, LivingEntity victim) {
		if (attacker == null || victim == attacker || !victim.isAlive() || victim.isSpectator() || victim instanceof ArmorStand) return false;
		if (attacker instanceof VoidBoss) return victim instanceof Player p && !p.isCreative();
		if (attacker.isAlliedTo(victim)) return false;
		return !(victim instanceof Player other) || (attacker instanceof Player self && self.canHarmPlayer(other));
	}

	public static List<LivingEntity> around(ServerLevel level, LivingEntity attacker, Vec3 center, double radius) {
		return level.getEntitiesOfClass(LivingEntity.class,
				new net.minecraft.world.phys.AABB(center, center).inflate(radius),
				e -> canHurt(attacker, e) && e.position().add(0, e.getBbHeight() / 2, 0).distanceTo(center) <= radius + e.getBbWidth() / 2);
	}

	public static List<LivingEntity> hostiles(ServerLevel level, LivingEntity attacker, double radius) {
		return around(level, attacker, attacker.position(), radius).stream().filter(e -> e instanceof Enemy).toList();
	}

	public static boolean hurt(ServerLevel level, LivingEntity victim, DamageSource source, float amount) {
		victim.invulnerableTime = 0;
		return victim.hurtServer(level, source, amount);
	}

	public static DamageSource source(ServerLevel level, ResourceKey<DamageType> type, Entity direct, Entity owner) {
		return level.damageSources().source(type, direct, owner);
	}

	public static void knock(LivingEntity victim, Vec3 from, double strength, double lift) {
		Vec3 away = victim.position().subtract(from).multiply(1, 0, 1).normalize().scale(strength);
		victim.setDeltaMovement(away.x, lift, away.z);
		victim.hurtMarked = true;
	}

	public static void particles(ServerLevel level, ParticleOptions type, Vec3 at, int count, double spread, double speed) {
		level.sendParticles(type, at.x, at.y, at.z, count, spread, spread, spread, speed);
	}

	public static void ring(ServerLevel level, ParticleOptions type, Vec3 center, double radius) {
		int points = (int) Math.max(12, radius * 8);
		for (int i = 0; i < points; i++) {
			double a = i * Math.PI * 2 / points;
			level.sendParticles(type, center.x + Math.cos(a) * radius, center.y + 0.15, center.z + Math.sin(a) * radius, 1, 0, 0, 0, 0);
		}
	}

	public static void sound(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
		level.playSound(null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, volume, pitch);
	}

	/** On-hit passives for the Void Blade and Rift Scythe. */
	public static void onMeleeHit(LivingEntity victim, DamageSource source) {
		if (chaining || !(source.getEntity() instanceof Player player) || source.getDirectEntity() != player) return;
		if (!(victim.level() instanceof ServerLevel level)) return;
		chaining = true;
		try {
			if (player.getMainHandItem().is(ModContent.BLADE)) {
				mark(level, player, victim);
			} else if (player.getMainHandItem().is(ModContent.SCYTHE)) {
				int reaped = 0;
				for (LivingEntity other : around(level, player, victim.position(), 3.0)) {
					if (other == victim) continue;
					if (hurt(level, other, level.damageSources().playerAttack(player), 6.0F)) reaped++;
				}
				if (reaped > 0) player.heal(Math.min(reaped, 3) * 2.0F);
				particles(level, ParticleTypes.SWEEP_ATTACK, victim.position().add(0, 1, 0), 3, 1.0, 0);
				sound(level, victim.position(), ModContent.SWEEP, 0.7F, 1.0F);
			}
		} finally {
			chaining = false;
		}
	}

	private static void mark(ServerLevel level, Player player, LivingEntity victim) {
		long now = level.getGameTime();
		if (MARKS.size() > 256) MARKS.values().removeIf(m -> m[1] < now);
		int[] mark = MARKS.computeIfAbsent(victim.getUUID(), u -> new int[2]);
		if (mark[1] < now) mark[0] = 0;
		mark[0]++;
		mark[1] = (int) now + 80;
		Vec3 chest = victim.position().add(0, victim.getBbHeight() * 0.6, 0);
		particles(level, ModContent.RUNE, chest.add(0, 0.6, 0), mark[0] * 2, 0.25, 0);
		if (mark[0] >= 3 && victim.isAlive()) {
			MARKS.remove(victim.getUUID());
			hurt(level, victim, level.damageSources().source(RUPTURE, player), 10.0F);
			particles(level, ModContent.SPARK, chest, 45, 0.3, 0.45);
			sound(level, chest, ModContent.RUPTURE, 1.0F, 1.0F);
		}
	}
}
