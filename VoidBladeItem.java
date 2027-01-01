package dev.voidguillotine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The duelist's sword: every third hit ruptures, and Phase Step dashes through enemies. */
public class VoidBladeItem extends Item {
	public VoidBladeItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
		if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;

		Vec3 look = player.getLookAngle().multiply(1, 0.3, 1).normalize();
		Vec3 start = player.position().add(0, 1, 0);
		boolean killed = false;
		java.util.Set<LivingEntity> hit = new java.util.HashSet<>();
		for (double d = 1; d <= 7; d += 1) {
			Vec3 at = start.add(look.scale(d));
			Combat.particles(server, ModContent.SPARK, at, 5, 0.25, 0.02);
			for (LivingEntity v : Combat.around(server, player, at, 1.4)) {
				if (hit.add(v) && Combat.hurt(server, v, level.damageSources().playerAttack(player), 10.0F)) killed |= !v.isAlive();
			}
		}
		player.setDeltaMovement(look.scale(1.9).add(0, 0.12, 0));
		player.hurtMarked = true;
		player.fallDistance = 0;
		Combat.sound(server, player.position(), ModContent.DASH, 1.0F, 1.0F);
		// A kill resets the step almost at once, so skilled play chains between enemies.
		player.getCooldowns().addCooldown(stack, killed ? 10 : 70);
		return InteractionResult.SUCCESS;
	}
}
