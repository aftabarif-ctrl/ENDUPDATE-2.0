package dev.voidguillotine;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Used on a Void Altar in the End to call the Executioner. */
public class VoidSigilItem extends Item {
	public VoidSigilItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		if (!level.getBlockState(pos).is(ModContent.ALTAR)) return InteractionResult.PASS;
		if (!(level instanceof ServerLevel server) || !(context.getPlayer() instanceof ServerPlayer player)) {
			return InteractionResult.SUCCESS;
		}
		if (level.dimension() != Level.END) {
			player.sendSystemMessage(Component.translatable("voidguillotine.sigil.wrong_dimension"));
			return InteractionResult.FAIL;
		}
		if (!server.getEntitiesOfClass(ExecutionerEntity.class, player.getBoundingBox().inflate(128.0)).isEmpty()) {
			player.sendSystemMessage(Component.translatable("voidguillotine.sigil.exists"));
			return InteractionResult.FAIL;
		}
		ExecutionerEntity boss = new ExecutionerEntity(ModContent.EXECUTIONER, server);
		boss.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
		boss.beginSummon();
		server.addFreshEntity(boss);
		Combat.sound(server, boss.position(), ModContent.OVERLOAD, 4.0F, 0.5F);
		context.getItemInHand().consume(1, player);
		return InteractionResult.SUCCESS;
	}
}
