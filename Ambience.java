package dev.voidguillotine.client;

import dev.voidguillotine.ExecutionerEntity;
import dev.voidguillotine.ModContent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Client tick: boss music and drifting particles around void blocks. */
final class Ambience {
	private static BossMusic music;

	static void tick(Minecraft client) {
		ClientLevel level = client.level;
		if (level == null || client.player == null) {
			music = null;
			return;
		}
		ExecutionerEntity boss = null;
		for (Entity e : level.entitiesForRendering()) {
			if (e instanceof ExecutionerEntity x && x.isAlive() && x.distanceTo(client.player) < 64) boss = x;
		}
		if (boss == null) {
			if (music != null) music.fading = true;
			if (music != null && music.isStopped()) music = null;
		} else {
			client.getMusicManager().stopPlaying();
			var wanted = boss.getHealth() < boss.getMaxHealth() * 0.33F ? ModContent.MUSIC_ENRAGED : ModContent.MUSIC_BOSS;
			if (music == null || music.track != wanted || music.fading || music.isStopped()) {
				if (music != null) music.fading = true;
				music = new BossMusic(wanted);
				client.getSoundManager().play(music);
			}
		}

		if (client.isPaused()) return;
		RandomSource random = level.getRandom();
		BlockPos center = client.player.blockPosition();
		for (int i = 0; i < 60; i++) {
			BlockPos pos = center.offset(random.nextInt(25) - 12, random.nextInt(13) - 5, random.nextInt(25) - 12);
			BlockState state = level.getBlockState(pos);
			if (state.is(ModContent.CRYSTAL_CLUSTER) || state.is(ModContent.ALTAR) || state.is(ModContent.LANTERN) || state.is(ModContent.CHISELED)) {
				level.addParticle(ModContent.SPARK, pos.getX() + random.nextDouble(), pos.getY() + 0.5 + random.nextDouble(),
						pos.getZ() + random.nextDouble(), 0, 0.02, 0);
			}
		}
		if (level.dimension() == Level.END && random.nextInt(3) == 0) {
			level.addParticle(ModContent.SPARK, client.player.getX() + random.nextInt(21) - 10, client.player.getY() + random.nextInt(7),
					client.player.getZ() + random.nextInt(21) - 10, 0, 0.01, 0);
		}
	}
}
