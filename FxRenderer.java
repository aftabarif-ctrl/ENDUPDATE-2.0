package dev.voidguillotine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import dev.voidguillotine.OrbitEntity;
import dev.voidguillotine.SingularityEntity;
import dev.voidguillotine.VoidBoltEntity;
import dev.voidguillotine.VoidGuillotine;
import dev.voidguillotine.VoidSpikeEntity;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

/** Renders bolts, spikes, black holes and the orbit ring, always at full brightness. */
public class FxRenderer<T extends Entity> extends EntityRenderer<T, FxRenderState> {
	private static final int FULL_BRIGHT = 15728880;

	private final FxModel shard;
	private final FxModel spike;
	private final FxModel singularity;
	private final FxModel bolt;

	public FxRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shard = new FxModel(context.bakeLayer(VoidGuillotineClient.SHARD));
		this.spike = new FxModel(context.bakeLayer(VoidGuillotineClient.SPIKE));
		this.singularity = new FxModel(context.bakeLayer(VoidGuillotineClient.SINGULARITY));
		this.bolt = new FxModel(context.bakeLayer(VoidGuillotineClient.BOLT));
	}

	@Override
	public FxRenderState createRenderState() {
		return new FxRenderState();
	}

	@Override
	public void extractRenderState(T entity, FxRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.age = entity.tickCount + partialTick;
		if (entity instanceof OrbitEntity orbit) state.data = orbit.mask() | 1 << 8;
		else if (entity instanceof VoidSpikeEntity s) state.data = s.delay() | 2 << 8;
		else if (entity instanceof SingularityEntity) state.data = 3 << 8;
		else if (entity instanceof VoidBoltEntity b) state.data = (b.isShard() ? 1 : 0) | 4 << 8;
	}

	@Override
	public void submit(FxRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
		int value = state.data & 255;
		float age = state.age;
		switch (state.data >> 8) {
			case 1 -> { // orbit ring
				for (int i = 0; i < OrbitEntity.SHARDS; i++) {
					if ((value & 1 << i) == 0) continue;
					float angle = age * 4.5F + i * 360.0F / OrbitEntity.SHARDS;
					double rad = Math.toRadians(angle);
					pose.pushPose();
					pose.translate(Math.cos(rad) * 1.25, 1.0 + Math.sin(age * 0.12 + i * 1.7) * 0.18, Math.sin(rad) * 1.25);
					pose.rotateDegrees(Axis.YP, -angle);
					pose.rotateDegrees(Axis.XP, 18);
					draw(shard, "shard", state, pose, collector, 0.65F);
					pose.popPose();
				}
			}
			case 2 -> { // spike: erupts after its delay, then sinks
				float t = age - value;
				if (t < 0) break;
				float out = Math.min(1, t / 3) * (t > 13 ? Math.max(0, 1 - (t - 13) / 5) : 1);
				if (out <= 0) break;
				pose.pushPose();
				pose.scale(-1, -1, 1);
				pose.translate(0, -1.5 * out, 0);
				pose.scale(1, out, 1);
				submitModel(spike, "spike", state, pose, collector);
				pose.popPose();
			}
			case 3 -> { // black hole
				float size = Math.min(1, age / 10) * (age > 70 ? Math.max(0.1F, (80 - age) / 10) : 1);
				pose.pushPose();
				pose.rotateDegrees(Axis.YP, age * 11);
				pose.rotateDegrees(Axis.XP, (float) Math.sin(age * 0.08F) * 25);
				draw(singularity, "singularity", state, pose, collector, size * 1.4F);
				pose.popPose();
			}
			case 4 -> {
				pose.pushPose();
				pose.rotateDegrees(Axis.YP, age * 25);
				pose.rotateDegrees(Axis.XP, age * 19);
				if (value == 1) draw(shard, "shard", state, pose, collector, 0.7F);
				else draw(bolt, "bolt", state, pose, collector, 1.0F);
				pose.popPose();
			}
			default -> { }
		}
		super.submit(state, pose, collector, camera);
	}

	private void draw(FxModel model, String name, FxRenderState state, PoseStack pose, SubmitNodeCollector collector, float scale) {
		pose.pushPose();
		pose.scale(-scale, -scale, scale);
		submitModel(model, name, state, pose, collector);
		pose.popPose();
	}

	private void submitModel(FxModel model, String name, FxRenderState state, PoseStack pose, SubmitNodeCollector collector) {
		Identifier texture = VoidGuillotine.id("textures/entity/" + name + ".png");
		collector.submitModel(model, state, pose, RenderTypes.entityCutout(texture), FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
	}
}
