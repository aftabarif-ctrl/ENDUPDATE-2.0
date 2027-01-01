package dev.voidguillotine.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/** Drifting spark, or a slow rising rune used for attack warnings. */
public class VoidParticle extends SingleQuadParticle {
	VoidParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, TextureAtlasSprite sprite, boolean rune) {
		super(level, x, y, z, vx, vy, vz, sprite);
		this.xd = vx;
		this.yd = rune ? 0.012 : vy;
		this.zd = vz;
		this.gravity = 0;
		this.friction = 0.92F;
		this.hasPhysics = false;
		this.lifetime = rune ? 14 : 10 + this.random.nextInt(12);
		this.quadSize = rune ? 0.17F : 0.07F + this.random.nextFloat() * 0.06F;
	}

	@Override
	protected Layer getLayer() {
		return Layer.OPAQUE;
	}
}
