package dev.voidguillotine.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/** Looping fight music, faded in and out, not tied to a position. */
public class BossMusic extends AbstractTickableSoundInstance {
	final SoundEvent track;
	boolean fading;

	BossMusic(SoundEvent track) {
		super(track, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
		this.track = track;
		this.looping = true;
		this.delay = 0;
		this.volume = 0.05F;
		this.relative = true;
		this.attenuation = SoundInstance.Attenuation.NONE;
	}

	@Override
	public void tick() {
		volume = fading ? volume - 0.025F : Math.min(0.8F, volume + 0.03F);
		if (volume <= 0) stop();
	}
}
