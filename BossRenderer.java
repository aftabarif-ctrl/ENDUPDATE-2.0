package dev.voidguillotine.client;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.voidguillotine.VoidBoss;
import dev.voidguillotine.VoidGuillotine;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class BossRenderer extends MobRenderer<VoidBoss, BossRenderState, BossModel> {
	private final Identifier texture;

	public BossRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String name) {
		super(context, new BossModel(context.bakeLayer(layer), name.equals("warden")), name.equals("warden") ? 0.8F : 1.1F);
		this.texture = VoidGuillotine.id("textures/entity/" + name + ".png");
		Identifier glow = VoidGuillotine.id("textures/entity/" + name + "_glow.png");
		this.addLayer(new RenderLayer<BossRenderState, BossModel>(this) {
			@Override
			public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, BossRenderState state, float yRot, float xRot) {
				collector.submitModel(getParentModel(), state, poseStack, RenderTypes.eyes(glow), light, OverlayTexture.NO_OVERLAY, -1);
			}
		});
	}

	@Override
	public BossRenderState createRenderState() {
		return new BossRenderState();
	}

	@Override
	public void extractRenderState(VoidBoss entity, BossRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.anim = entity.anim();
		state.animTime = entity.animTicks + partialTick;
		state.healthFraction = entity.getHealth() / entity.getMaxHealth();
		// The death animation replaces the vanilla sideways flop and red tint.
		state.deathTime = 0;
		state.hasRedOverlay = entity.hurtTime > 0 && entity.isAlive();
	}

	@Override
	public Identifier getTextureLocation(BossRenderState state) {
		return texture;
	}
}
