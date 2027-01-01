package dev.voidguillotine.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/** Procedural idle and walk motion with keyframed attacks layered on top. */
public class BossModel extends EntityModel<BossRenderState> {
	private static final float RAD = (float) (Math.PI / 180.0);
	private final boolean warden;
	private final Map<String, ModelPart> parts = new HashMap<>();

	public BossModel(ModelPart root, boolean warden) {
		super(root);
		this.warden = warden;
		Models.PATHS.get(warden ? "warden" : "executioner").forEach((name, path) -> {
			ModelPart part = root;
			for (String step : path) part = part.getChild(step);
			parts.put(name, part);
		});
	}

	@Override
	public void setupAnim(BossRenderState state) {
		super.setupAnim(state);
		float age = state.ageInTicks;
		boolean alive = state.anim != 9;
		ModelPart head = parts.get("head");
		if (state.anim == 0) {
			head.yRot += state.yRot * RAD;
			head.xRot += state.xRot * RAD;
		}
		if (warden) {
			if (alive) {
				parts.get("body").y += (float) Math.sin(age * 0.08F) * 2.0F;
				parts.get("ring").yRot += age * 0.06F;
				parts.get("left_fist").y += (float) Math.sin(age * 0.11F + 1.5F) * 2.0F;
				parts.get("right_fist").y += (float) Math.sin(age * 0.11F + 4.0F) * 2.0F;
			}
			apply(Anims.WARDEN.get(state.anim), state.animTime);
			return;
		}
		float walk = state.walkAnimationPos * 0.55F;
		float speed = Math.min(state.walkAnimationSpeed, 1.0F);
		if (state.anim == 0) {
			parts.get("left_leg").xRot += (float) Math.cos(walk) * 0.8F * speed;
			parts.get("right_leg").xRot -= (float) Math.cos(walk) * 0.8F * speed;
			parts.get("left_shin").xRot += Math.max(0, (float) Math.sin(walk)) * 0.7F * speed;
			parts.get("right_shin").xRot += Math.max(0, (float) -Math.sin(walk)) * 0.7F * speed;
			parts.get("left_arm").xRot -= (float) Math.cos(walk) * 0.35F * speed;
			parts.get("right_arm").xRot += (float) Math.cos(walk) * 0.2F * speed;
			parts.get("body").y += (float) Math.sin(age * 0.07F) * 0.8F;
		}
		if (alive) {
			parts.get("cape").xRot += speed * 0.6F + (float) Math.sin(age * 0.09F) * 0.05F;
			parts.get("cape_mid").xRot += (float) Math.sin(age * 0.09F - 1) * 0.1F;
			parts.get("cape_end").xRot += (float) Math.sin(age * 0.09F - 2) * 0.15F;
			parts.get("crown").y += (float) Math.sin(age * 0.1F);
			parts.get("crown").yRot += age * 0.05F;
			// The halo of blades turns faster and flares wider as the fight goes on.
			float rage = state.healthFraction < 0.33F ? 3 : state.healthFraction < 0.66F ? 2 : 1;
			parts.get("halo").zRot += (float) Math.sin(age * 0.03F * rage) * 0.25F;
			for (int i = 0; i < 6; i++) {
				ModelPart blade = parts.get("halo_" + i);
				float flare = 1.0F + (rage - 1) * 0.12F + (float) Math.sin(age * 0.1F + i) * 0.05F;
				blade.x *= flare;
				blade.y *= flare;
			}
		}
		apply(Anims.EXEC.get(state.anim), state.animTime);
	}

	private void apply(Map<String, float[][]> tracks, float time) {
		if (tracks == null) return;
		tracks.forEach((name, keys) -> {
			ModelPart part = parts.get(name);
			float[] a = keys[0];
			float[] b = keys[keys.length - 1];
			for (float[] key : keys) {
				if (key[0] >= time) {
					b = key;
					break;
				}
				a = key;
			}
			float f = b[0] > a[0] ? Math.max(0, Math.min(1, (time - a[0]) / (b[0] - a[0]))) : 1;
			f = f * f * (3 - 2 * f);
			part.xRot += (a[1] + (b[1] - a[1]) * f) * RAD;
			part.yRot += (a[2] + (b[2] - a[2]) * f) * RAD;
			part.zRot += (a[3] + (b[3] - a[3]) * f) * RAD;
			part.y += a[4] + (b[4] - a[4]) * f;
		});
	}
}
