package dev.voidguillotine;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Attack: launch one shard. Use: volley at nearby monsters. Sneak + use: nova. Passive: blocks projectiles. */
public class VoidOrbitItem extends Item {
	private static final Map<UUID, OrbitEntity> ORBITS = new HashMap<>();

	public VoidOrbitItem(Item.Properties properties) {
		super(properties);
	}

	private static OrbitEntity orbit(ServerLevel level, Player player) {
		OrbitEntity orbit = ORBITS.get(player.getUUID());
		if (orbit == null || orbit.isRemoved() || orbit.level() != level) {
			OrbitEntity old = orbit;
			orbit = OrbitEntity.create(level, player);
			if (old != null) orbit.restore(old, level.getGameTime());
			ORBITS.put(player.getUUID(), orbit);
		}
		return orbit;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
		if (entity instanceof Player player && !player.isSpectator()
				&& (slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND)) {
			orbit(level, player);
		}
	}

	public static void launchOne(ServerPlayer player) {
		if (!player.getMainHandItem().is(ModContent.ORBIT) || player.isSpectator() || !player.isAlive()) return;
		ServerLevel level = (ServerLevel) player.level();
		if (!orbit(level, player).consume()) return;

		// Lock onto whatever is closest to the crosshair.
		LivingEntity best = null;
		double bestDot = 0.93;
		for (LivingEntity e : Combat.around(level, player, player.position(), 32)) {
			double dot = e.position().add(0, e.getBbHeight() / 2, 0).subtract(player.getEyePosition()).normalize().dot(player.getLookAngle());
			if (dot > bestDot) {
				best = e;
				bestDot = dot;
			}
		}
		fire(level, player, player.getLookAngle(), best, 9.0F);
	}

	private static void fire(ServerLevel level, Player player, Vec3 direction, LivingEntity target, float damage) {
		Vec3 from = player.getEyePosition().add(direction.scale(0.8));
		VoidBoltEntity shard = VoidBoltEntity.create(level, player, from, direction.scale(1.4), damage);
		shard.asShard();
		if (target != null) shard.homeOn(target, 0.35);
		level.addFreshEntity(shard);
		Combat.sound(level, from, ModContent.THROW, 0.7F, 1.6F);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
		if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
		OrbitEntity orbit = orbit(server, player);
		if (orbit.count() == 0) return InteractionResult.FAIL;

		if (player.isShiftKeyDown()) {
			int shards = orbit.count();
			while (orbit.consume()) { }
			for (LivingEntity v : Combat.around(server, player, player.position(), 6)) {
				Combat.hurt(server, v, level.damageSources().playerAttack(player), 3.0F * shards);
				Combat.knock(v, player.position(), 1.4, 0.5);
			}
			Combat.ring(server, ModContent.SPARK, player.position().add(0, 1, 0), 3);
			Combat.ring(server, ModContent.SPARK, player.position().add(0, 1, 0), 6);
			Combat.sound(server, player.position(), ModContent.RUPTURE, 1.5F, 0.7F);
			player.getCooldowns().addCooldown(stack, 160);
		} else {
			List<LivingEntity> targets = Combat.hostiles(server, player, 18);
			if (targets.isEmpty()) return InteractionResult.FAIL;
			for (int i = 0; orbit.consume(); i++) {
				LivingEntity target = targets.get(i % targets.size());
				Vec3 dir = target.getEyePosition().subtract(player.getEyePosition()).normalize()
						.add(0, 0.35, 0).yRot((i - 2.5F) * 0.22F).normalize();
				fire(server, player, dir, target, 7.0F);
			}
			player.getCooldowns().addCooldown(stack, 100);
		}
		return InteractionResult.SUCCESS;
	}
}
