package dev.voidguillotine;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class VoidGuillotineItem extends Item {
	private static final int OVERLOAD_TICKS = 120;   // 6 seconds
	private static final int COOLDOWN_TICKS = 200;   // 10 seconds
	private static final Map<UUID, VoidBladeEntity> ACTIVE = new HashMap<>();

	public VoidGuillotineItem(Item.Properties properties) {
		super(properties);
	}

	public static void throwBlade(ServerPlayer player) {
		ItemStack stack = player.getMainHandItem();
		if (!stack.is(ModContent.GUILLOTINE) || player.isSpectator() || !player.isAlive()) return;

		ServerLevel level = (ServerLevel) player.level();
		VoidBladeEntity old = ACTIVE.get(player.getUUID());
		if (old != null && !old.isRemoved() && old.level() == level) return; // one blade at a time

		boolean overloaded = isOverloaded(stack, level);
		int rift = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(ModContent.EVENT_HORIZON)
				.map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack)).orElse(0);
		// Overload fans out three crescents; only the middle one carries Event Horizon.
		for (int i = overloaded ? -1 : 0; i <= (overloaded ? 1 : 0); i++) {
			VoidBladeEntity blade = new VoidBladeEntity(ModContent.BLADE_ENTITY, level);
			blade.launch(player, overloaded, i == 0 ? rift : 0, i * 0.38F);
			level.addFreshEntity(blade);
			if (i == 0) ACTIVE.put(player.getUUID(), blade);
		}
		stack.set(ModContent.AWAY_UNTIL, level.getGameTime() + 100); // safety expiry
		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModContent.THROW,
				SoundSource.PLAYERS, 1.0F, overloaded ? 1.35F : 1.0F);
	}

	public static boolean isOverloaded(ItemStack stack, Level level) {
		return stack.getOrDefault(ModContent.OVERLOAD_UNTIL, 0L) > level.getGameTime();
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (player.getCooldowns().isOnCooldown(stack) || isOverloaded(stack, level)) return InteractionResult.FAIL;

		if (!level.isClientSide()) {
			stack.set(ModContent.OVERLOAD_UNTIL, level.getGameTime() + OVERLOAD_TICKS);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), ModContent.OVERLOAD, SoundSource.PLAYERS, 1.0F, 1.0F);
			((ServerLevel) level).sendParticles(ParticleTypes.REVERSE_PORTAL,
					player.getX(), player.getY() + 1.0, player.getZ(), 80, 0.4, 0.7, 0.4, 0.15);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
		if (!(entity instanceof Player player)) return;
		long now = level.getGameTime();
		Long until = stack.get(ModContent.OVERLOAD_UNTIL);
		boolean held = slot == EquipmentSlot.MAINHAND;

		if (until != null && until <= now) {
			stack.remove(ModContent.OVERLOAD_UNTIL);
			player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
			level.playSound(null, player.getX(), player.getY(), player.getZ(), ModContent.POWERDOWN, SoundSource.PLAYERS, 0.8F, 1.0F);
		} else if (until != null && held && now % 2 == 0) {
			level.sendParticles(new DustParticleOptions(0xB04CFF, 1.0F), player.getX(), player.getY() + 1.0, player.getZ(), 5, 0.5, 0.6, 0.5, 0.0);
			level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 4, 0.3, 0.4, 0.3, 0.6);
		}
		if (held && now % 40 == 0) {
			level.playSound(null, player.getX(), player.getY(), player.getZ(), ModContent.HUM, SoundSource.PLAYERS, 0.15F, until != null ? 1.6F : 1.0F);
		}
	}

	/** Stops the first-person re-equip dip every time the weapon's state changes. */
	@Override
	public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
		return false;
	}
}
