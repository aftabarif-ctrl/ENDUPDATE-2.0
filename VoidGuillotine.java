package dev.voidguillotine;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.GenerationStep;

public class VoidGuillotine implements ModInitializer {
	public static final String MOD_ID = "voidguillotine";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModContent.init();
		FabricDefaultAttributeRegistry.register(ModContent.EXECUTIONER, ExecutionerEntity.attributes());
		FabricDefaultAttributeRegistry.register(ModContent.WARDEN, RiftWardenEntity.attributes());

		PayloadTypeRegistry.serverboundPlay().register(ThrowPayload.TYPE, ThrowPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(ThrowPayload.TYPE, (payload, context) -> {
			VoidGuillotineItem.throwBlade(context.player());
			VoidOrbitItem.launchOne(context.player());
		});

		ServerLivingEntityEvents.AFTER_DAMAGE.register((victim, source, base, taken, blocked) -> {
			if (!blocked && taken > 0) Combat.onMeleeHit(victim, source);
		});

		ore("void_ore", GenerationStep.Decoration.UNDERGROUND_ORES);
		ore("void_crystals", GenerationStep.Decoration.VEGETAL_DECORATION);
	}

	private static void ore(String name, GenerationStep.Decoration step) {
		BiomeModifications.addFeature(BiomeSelectors.foundInTheEnd(), step,
				ResourceKey.create(Registries.PLACED_FEATURE, id(name)));
	}
}
