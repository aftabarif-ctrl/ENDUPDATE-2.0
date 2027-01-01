package dev.voidguillotine.client;

import com.mojang.serialization.MapCodec;
import org.jspecify.annotations.Nullable;

import dev.voidguillotine.ModContent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

/** Picks one of 24 pre-rotated blade models, or 100 for the empty ring while the blade is away. */
public record BladeSpinProperty() implements RangeSelectItemModelProperty {
	public static final MapCodec<BladeSpinProperty> MAP_CODEC = MapCodec.unit(new BladeSpinProperty());
	private static final int FRAMES = 24;

	@Override
	public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
		ClientLevel world = level != null ? level : Minecraft.getInstance().level;
		long now = world != null ? world.getGameTime() : 0L;
		boolean overloaded = stack.getOrDefault(ModContent.OVERLOAD_UNTIL, 0L) > now;
		double turnsPerSecond;

		if (stack.is(ModContent.CRESCENT)) {
			turnsPerSecond = overloaded ? 6.0 : 3.0;
		} else {
			if (stack.getOrDefault(ModContent.AWAY_UNTIL, 0L) > now) return 100.0F;
			Long returned = stack.get(ModContent.RETURNED_AT);
			boolean justCaught = returned != null && now - returned >= 0 && now - returned < 12;
			turnsPerSecond = overloaded ? 3.0 : justCaught ? 2.0 : 0.5;
		}
		double turns = System.currentTimeMillis() % 100_000L / 1000.0 * turnsPerSecond;
		return (float) Math.floor((turns - Math.floor(turns)) * FRAMES);
	}

	@Override
	public MapCodec<BladeSpinProperty> type() {
		return MAP_CODEC;
	}
}
