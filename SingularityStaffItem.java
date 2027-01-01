package dev.voidguillotine;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The caster's weapon. Use: three bolts. Sneak + use: throw a black hole. */
public class SingularityStaffItem extends Item {
	public SingularityStaffItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(stack)) return InteractionResult.FAIL;
		if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;

		Vec3 look = player.getLookAngle();
		Vec3 from = player.getEyePosition().add(look.scale(1.2));
		if (player.isShiftKeyDown()) {
			server.addFreshEntity(SingularityEntity.create(server, player, from, look.scale(0.55), 8.0F));
			player.getCooldowns().addCooldown(stack, 260);
		} else {
			for (int i = -1; i <= 1; i++) {
				server.addFreshEntity(VoidBoltEntity.create(server, player, from, look.yRot(i * 0.12F).scale(1.2), 7.0F));
			}
			Combat.sound(server, from, ModContent.ORB, 1.0F, 1.3F);
			player.getCooldowns().addCooldown(stack, 30);
		}
		return InteractionResult.SUCCESS;
	}
}
