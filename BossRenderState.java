package dev.voidguillotine.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class BossRenderState extends LivingEntityRenderState {
	public int anim;
	public float animTime;
	public float healthFraction = 1;
}
