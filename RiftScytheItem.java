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

/** The crowd reaper: swings cleave and heal. Use: spike rift. Sneak + use: harvest (pull everything in). */
public class RiftScytheItem extends Item {
	public RiftScytheItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
		if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;

		if (player.isShiftKeyDown()) {
			Vec3 c = player.position();
			for (LivingEntity v : Combat.around(server, player, c, 9)) {
				Vec3 pull = c.subtract(v.position()).multiply(1, 0, 1);
				if (v.getMaxHealth() < 200) {
					v.setDeltaMovement(pull.scale(0.18).add(0, 0.35, 0));
					v.hurtMarked = true;
				}
				// No direct entity, so this does not count as a swing and set off the cleave.
				Combat.hurt(server, v, Combat.source(server, Combat.SINGULARITY, null, player), 4.0F);
			}
			Combat.ring(server, ModContent.RUNE, c, 9);
			Combat.ring(server, ModContent.SPARK, c, 4);
		} else {
			Vec3 dir = player.getLookAngle().multiply(1, 0, 1).normalize();
			for (int line = -1; line <= 1; line++) {
				Vec3 d = dir.yRot(line * 0.4F);
				for (int i = 1; i <= 8; i++) {
					VoidSpikeEntity.spawn(server, player, player.position().add(d.scale(1.3 * i + 0.4)), i * 2, 9.0F);
				}
			}
		}
		Combat.sound(server, player.position(), ModContent.SWEEP, 1.5F, 0.6F);
		player.getCooldowns().addCooldown(stack, 140);
		return InteractionResult.SUCCESS;
	}
}
