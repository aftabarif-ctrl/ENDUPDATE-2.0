package dev.voidguillotine.client;

import dev.voidguillotine.ModContent;
import dev.voidguillotine.ThrowPayload;
import dev.voidguillotine.VoidGuillotine;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
import net.minecraft.core.particles.SimpleParticleType;

public class VoidGuillotineClient implements ClientModInitializer {
	static final ModelLayerLocation EXECUTIONER = layer("executioner");
	static final ModelLayerLocation WARDEN = layer("warden");
	static final ModelLayerLocation SHARD = layer("shard");
	static final ModelLayerLocation SPIKE = layer("spike");
	static final ModelLayerLocation SINGULARITY = layer("singularity");
	static final ModelLayerLocation BOLT = layer("bolt");

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(VoidGuillotine.id(name), "main");
	}

	@Override
	public void onInitializeClient() {
		RangeSelectItemModelProperties.ID_MAPPER.put(VoidGuillotine.id("blade_spin"), BladeSpinProperty.MAP_CODEC);

		ModelLayerRegistry.registerModelLayer(EXECUTIONER, Models::executioner);
		ModelLayerRegistry.registerModelLayer(WARDEN, Models::warden);
		ModelLayerRegistry.registerModelLayer(SHARD, Models::shard);
		ModelLayerRegistry.registerModelLayer(SPIKE, Models::spike);
		ModelLayerRegistry.registerModelLayer(SINGULARITY, Models::singularity);
		ModelLayerRegistry.registerModelLayer(BOLT, Models::bolt);

		EntityRenderers.register(ModContent.BLADE_ENTITY, context -> new ThrownItemRenderer<>(context, 1.6F, true));
		EntityRenderers.register(ModContent.EXECUTIONER, context -> new BossRenderer(context, EXECUTIONER, "executioner"));
		EntityRenderers.register(ModContent.WARDEN, context -> new BossRenderer(context, WARDEN, "warden"));
		EntityRenderers.register(ModContent.BOLT, FxRenderer::new);
		EntityRenderers.register(ModContent.SPIKE_ENTITY, FxRenderer::new);
		EntityRenderers.register(ModContent.SINGULARITY_ENTITY, FxRenderer::new);
		EntityRenderers.register(ModContent.ORBIT_ENTITY, FxRenderer::new);

		particle(ModContent.SPARK, false);
		particle(ModContent.RUNE, true);
		ClientTickEvents.END_CLIENT_TICK.register(Ambience::tick);

		// Guillotine and Orbit replace the normal swing (and block breaking) with a ranged attack.
		ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
			if (player.isSpectator() || !(player.getMainHandItem().is(ModContent.GUILLOTINE)
					|| player.getMainHandItem().is(ModContent.ORBIT))) return false;
			if (clickCount != 0 && ClientPlayNetworking.canSend(ThrowPayload.TYPE)) {
				ClientPlayNetworking.send(new ThrowPayload());
			}
			return true;
		});
	}

	private static void particle(SimpleParticleType type, boolean rune) {
		ParticleProviderRegistry.getInstance().register(type, sprites ->
				(t, level, x, y, z, vx, vy, vz, random) -> new VoidParticle(level, x, y, z, vx, vy, vz, sprites.get(random), rune));
	}
}
