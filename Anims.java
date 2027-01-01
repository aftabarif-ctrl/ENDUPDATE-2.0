package dev.voidguillotine.client;

import java.util.HashMap;
import java.util.Map;

/** GENERATED keyframes: {tick, xRot, yRot, zRot, y offset}. Edit tools/anims.py. */
public final class Anims {
	public static final Map<Integer, Map<String, float[][]>> EXEC = new HashMap<>();
	static {
		EXEC.put(1, exec_combo());
		EXEC.put(2, exec_dash());
		EXEC.put(3, exec_slam());
		EXEC.put(4, exec_cast());
		EXEC.put(5, exec_blink());
		EXEC.put(6, exec_spikes());
		EXEC.put(7, exec_singularity());
		EXEC.put(8, exec_roar());
		EXEC.put(9, exec_death());
		EXEC.put(10, exec_spawn());
	}
	private static Map<String, float[][]> exec_combo() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("right_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {10.0F, -70.0F, 60.0F, 30.0F, 0.0F}, {15.0F, -75.0F, -70.0F, -10.0F, 0.0F}, {20.0F, -70.0F, -60.0F, 0.0F, 0.0F}, {23.0F, -80.0F, -70.0F, -20.0F, 0.0F}, {27.0F, -75.0F, 70.0F, 20.0F, 0.0F}, {34.0F, -170.0F, 0.0F, 10.0F, 0.0F}, {38.0F, -178.0F, 0.0F, 10.0F, 0.0F}, {42.0F, -35.0F, 0.0F, 0.0F, 0.0F}, {46.0F, -35.0F, 0.0F, 0.0F, 0.0F}, {54.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("torso", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {10.0F, 0.0F, 35.0F, 0.0F, 0.0F}, {15.0F, 8.0F, -35.0F, 0.0F, 0.0F}, {23.0F, 0.0F, -38.0F, 0.0F, 0.0F}, {27.0F, 8.0F, 35.0F, 0.0F, 0.0F}, {37.0F, -18.0F, 0.0F, 0.0F, 0.0F}, {42.0F, 32.0F, 0.0F, 0.0F, 0.0F}, {46.0F, 30.0F, 0.0F, 0.0F, 0.0F}, {54.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_forearm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {10.0F, -40.0F, 0.0F, 0.0F, 0.0F}, {15.0F, -5.0F, 0.0F, 0.0F, 0.0F}, {23.0F, -35.0F, 0.0F, 0.0F, 0.0F}, {27.0F, -5.0F, 0.0F, 0.0F, 0.0F}, {36.0F, -40.0F, 0.0F, 0.0F, 0.0F}, {42.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {54.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("left_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, -20.0F, 0.0F, -20.0F, 0.0F}, {27.0F, 10.0F, 0.0F, -10.0F, 0.0F}, {37.0F, -150.0F, 0.0F, -15.0F, 0.0F}, {42.0F, -30.0F, 0.0F, 0.0F, 0.0F}, {54.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> exec_dash() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("torso", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, 25.0F, 40.0F, 0.0F, 0.0F}, {16.0F, 38.0F, -20.0F, 0.0F, 0.0F}, {24.0F, 30.0F, -30.0F, 0.0F, 0.0F}, {34.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, 45.0F, 30.0F, 20.0F, 0.0F}, {16.0F, -85.0F, -10.0F, -10.0F, 0.0F}, {24.0F, -80.0F, -60.0F, 0.0F, 0.0F}, {34.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("left_leg", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, -35.0F, 0.0F, 0.0F, 0.0F}, {16.0F, -50.0F, 0.0F, 0.0F, 0.0F}, {24.0F, -30.0F, 0.0F, 0.0F, 0.0F}, {34.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_leg", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, 25.0F, 0.0F, 0.0F, 0.0F}, {16.0F, 45.0F, 0.0F, 0.0F, 0.0F}, {24.0F, 30.0F, 0.0F, 0.0F, 0.0F}, {34.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("cape", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, 10.0F, 0.0F, 0.0F, 0.0F}, {16.0F, 75.0F, 0.0F, 0.0F, 0.0F}, {26.0F, 50.0F, 0.0F, 0.0F, 0.0F}, {34.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> exec_slam() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("right_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, -165.0F, -15.0F, 0.0F, 0.0F}, {22.0F, -175.0F, -18.0F, 0.0F, 0.0F}, {25.0F, -40.0F, -20.0F, 0.0F, 0.0F}, {34.0F, -40.0F, -20.0F, 0.0F, 0.0F}, {46.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("left_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, -165.0F, 15.0F, 0.0F, 0.0F}, {22.0F, -175.0F, 18.0F, 0.0F, 0.0F}, {25.0F, -40.0F, 20.0F, 0.0F, 0.0F}, {34.0F, -40.0F, 20.0F, 0.0F, 0.0F}, {46.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("torso", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {20.0F, -25.0F, 0.0F, 0.0F, 0.0F}, {25.0F, 45.0F, 0.0F, 0.0F, 0.0F}, {34.0F, 40.0F, 0.0F, 0.0F, 0.0F}, {46.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, 0.0F, 0.0F, 0.0F, -7.0F}, {22.0F, 0.0F, 0.0F, 0.0F, -8.0F}, {25.0F, 0.0F, 0.0F, 0.0F, 5.0F}, {34.0F, 0.0F, 0.0F, 0.0F, 4.0F}, {46.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> exec_cast() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("left_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, -95.0F, 30.0F, -10.0F, 0.0F}, {18.0F, -105.0F, 0.0F, -40.0F, 0.0F}, {30.0F, -105.0F, 0.0F, -40.0F, 0.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, -20.0F, 0.0F, 30.0F, 0.0F}, {30.0F, -20.0F, 0.0F, 30.0F, 0.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("head", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, -12.0F, 0.0F, 0.0F, 0.0F}, {30.0F, -12.0F, 0.0F, 0.0F, 0.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("torso", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, -12.0F, -20.0F, 0.0F, 0.0F}, {30.0F, -8.0F, -20.0F, 0.0F, 0.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("halo", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, 0.0F, 0.0F, 90.0F, 0.0F}, {30.0F, 0.0F, 0.0F, 240.0F, 0.0F}, {40.0F, 0.0F, 0.0F, 360.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> exec_blink() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("torso", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {10.0F, 20.0F, 50.0F, 0.0F, 0.0F}, {22.0F, -10.0F, 50.0F, 0.0F, 0.0F}, {27.0F, 25.0F, -45.0F, 0.0F, 0.0F}, {36.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {10.0F, -40.0F, 0.0F, 50.0F, 0.0F}, {22.0F, -100.0F, 80.0F, 30.0F, 0.0F}, {27.0F, -70.0F, -70.0F, -10.0F, 0.0F}, {36.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {10.0F, 0.0F, 0.0F, 0.0F, 6.0F}, {16.0F, 0.0F, 0.0F, 0.0F, 6.0F}, {22.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {36.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> exec_spikes() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("right_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, -150.0F, 0.0F, 20.0F, 0.0F}, {17.0F, -20.0F, 0.0F, -5.0F, 0.0F}, {34.0F, -20.0F, 0.0F, -5.0F, 0.0F}, {44.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_forearm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, -20.0F, 0.0F, 0.0F, 0.0F}, {17.0F, 30.0F, 0.0F, 0.0F, 0.0F}, {34.0F, 30.0F, 0.0F, 0.0F, 0.0F}, {44.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("torso", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, -15.0F, 0.0F, 0.0F, 0.0F}, {17.0F, 40.0F, 0.0F, 0.0F, 0.0F}, {34.0F, 36.0F, 0.0F, 0.0F, 0.0F}, {44.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {17.0F, 0.0F, 0.0F, 0.0F, 6.0F}, {34.0F, 0.0F, 0.0F, 0.0F, 6.0F}, {44.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("left_leg", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {17.0F, -40.0F, 0.0F, 0.0F, 0.0F}, {34.0F, -40.0F, 0.0F, 0.0F, 0.0F}, {44.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_leg", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {17.0F, 30.0F, 0.0F, 0.0F, 0.0F}, {34.0F, 30.0F, 0.0F, 0.0F, 0.0F}, {44.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> exec_singularity() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("left_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, -130.0F, 40.0F, -10.0F, 0.0F}, {36.0F, -130.0F, 40.0F, -10.0F, 0.0F}, {40.0F, -80.0F, -15.0F, 0.0F, 0.0F}, {52.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, -130.0F, -40.0F, 10.0F, 0.0F}, {36.0F, -130.0F, -40.0F, 10.0F, 0.0F}, {40.0F, -80.0F, 15.0F, 0.0F, 0.0F}, {52.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("head", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, -20.0F, 0.0F, 0.0F, 0.0F}, {40.0F, 15.0F, 0.0F, 0.0F, 0.0F}, {52.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {24.0F, 0.0F, 0.0F, 0.0F, -6.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {52.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("halo", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {40.0F, 0.0F, 0.0F, 540.0F, 0.0F}, {52.0F, 0.0F, 0.0F, 720.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> exec_roar() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("torso", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, 40.0F, 0.0F, 0.0F, 0.0F}, {28.0F, -30.0F, 0.0F, 0.0F, 0.0F}, {55.0F, -28.0F, 0.0F, 0.0F, 0.0F}, {70.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("head", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, 30.0F, 0.0F, 0.0F, 0.0F}, {28.0F, -40.0F, 0.0F, 0.0F, 0.0F}, {55.0F, -38.0F, 0.0F, 0.0F, 0.0F}, {70.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("left_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, -30.0F, 40.0F, 20.0F, 0.0F}, {28.0F, -40.0F, 0.0F, -80.0F, 0.0F}, {55.0F, -40.0F, 0.0F, -80.0F, 0.0F}, {70.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, -30.0F, -40.0F, -20.0F, 0.0F}, {28.0F, -40.0F, 0.0F, 80.0F, 0.0F}, {55.0F, -40.0F, 0.0F, 80.0F, 0.0F}, {70.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, 0.0F, 0.0F, 0.0F, 5.0F}, {28.0F, 0.0F, 0.0F, 0.0F, -10.0F}, {55.0F, 0.0F, 0.0F, 0.0F, -10.0F}, {70.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("halo", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {70.0F, 0.0F, 0.0F, 720.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> exec_death() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("torso", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {15.0F, 35.0F, 0.0F, 0.0F, 0.0F}, {35.0F, -30.0F, 10.0F, 0.0F, 0.0F}, {60.0F, -35.0F, -10.0F, 0.0F, 0.0F}, {90.0F, -40.0F, 8.0F, 0.0F, 0.0F}, {120.0F, -45.0F, 0.0F, 0.0F, 0.0F}});
		m.put("head", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {15.0F, 35.0F, 0.0F, 0.0F, 0.0F}, {35.0F, -35.0F, -20.0F, 0.0F, 0.0F}, {60.0F, -40.0F, 20.0F, 0.0F, 0.0F}, {120.0F, -50.0F, 0.0F, 0.0F, 0.0F}});
		m.put("left_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {15.0F, 10.0F, 0.0F, 0.0F, 0.0F}, {40.0F, -30.0F, 0.0F, -70.0F, 0.0F}, {100.0F, -50.0F, 0.0F, -110.0F, 0.0F}, {120.0F, -20.0F, 0.0F, -150.0F, 0.0F}});
		m.put("right_arm", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {15.0F, 10.0F, 0.0F, 0.0F, 0.0F}, {40.0F, -30.0F, 0.0F, 70.0F, 0.0F}, {100.0F, -50.0F, 0.0F, 110.0F, 0.0F}, {120.0F, -20.0F, 0.0F, 150.0F, 0.0F}});
		m.put("left_leg", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {15.0F, -50.0F, 0.0F, 0.0F, 0.0F}, {50.0F, 10.0F, 0.0F, -8.0F, 0.0F}, {120.0F, 25.0F, 0.0F, -14.0F, 0.0F}});
		m.put("right_leg", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {15.0F, 20.0F, 0.0F, 0.0F, 0.0F}, {50.0F, 25.0F, 0.0F, 8.0F, 0.0F}, {120.0F, 40.0F, 0.0F, 14.0F, 0.0F}});
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {15.0F, 0.0F, 0.0F, 0.0F, 9.0F}, {35.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {120.0F, 0.0F, 0.0F, 0.0F, -28.0F}});
		m.put("halo", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {60.0F, 0.0F, 0.0F, 200.0F, 6.0F}, {120.0F, 0.0F, 0.0F, 1400.0F, 22.0F}});
		return m;
	}
	private static Map<String, float[][]> exec_spawn() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 56.0F}, {45.0F, 0.0F, 0.0F, 0.0F, -8.0F}, {60.0F, 0.0F, 0.0F, 0.0F, 4.0F}, {80.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("torso", new float[][] {{0.0F, 45.0F, 0.0F, 0.0F, 0.0F}, {45.0F, 30.0F, 0.0F, 0.0F, 0.0F}, {60.0F, -25.0F, 0.0F, 0.0F, 0.0F}, {72.0F, -20.0F, 0.0F, 0.0F, 0.0F}, {80.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("head", new float[][] {{0.0F, 40.0F, 0.0F, 0.0F, 0.0F}, {45.0F, 30.0F, 0.0F, 0.0F, 0.0F}, {60.0F, -35.0F, 0.0F, 0.0F, 0.0F}, {80.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_arm", new float[][] {{0.0F, -20.0F, 0.0F, 0.0F, 0.0F}, {55.0F, -20.0F, 0.0F, 0.0F, 0.0F}, {64.0F, -150.0F, 0.0F, 30.0F, 0.0F}, {74.0F, -150.0F, 0.0F, 30.0F, 0.0F}, {80.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("left_arm", new float[][] {{0.0F, -20.0F, 0.0F, 0.0F, 0.0F}, {55.0F, -20.0F, 0.0F, 0.0F, 0.0F}, {64.0F, -40.0F, 0.0F, -70.0F, 0.0F}, {74.0F, -40.0F, 0.0F, -70.0F, 0.0F}, {80.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		return m;
	}

	public static final Map<Integer, Map<String, float[][]>> WARDEN = new HashMap<>();
	static {
		WARDEN.put(1, warden_punch());
		WARDEN.put(2, warden_clap());
		WARDEN.put(3, warden_volley());
		WARDEN.put(9, warden_death());
		WARDEN.put(10, warden_spawn());
	}
	private static Map<String, float[][]> warden_punch() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("right_fist", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {10.0F, 0.0F, 0.0F, 0.0F, -4.0F}, {15.0F, -60.0F, 0.0F, 0.0F, 2.0F}, {20.0F, -60.0F, 0.0F, 0.0F, 0.0F}, {30.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {10.0F, -12.0F, -30.0F, 0.0F, 0.0F}, {15.0F, 20.0F, 25.0F, 0.0F, 0.0F}, {30.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> warden_clap() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("left_fist", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, 0.0F, 0.0F, 0.0F, -22.0F}, {22.0F, 0.0F, 0.0F, 0.0F, -24.0F}, {25.0F, 0.0F, 0.0F, 0.0F, 12.0F}, {32.0F, 0.0F, 0.0F, 0.0F, 12.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_fist", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {18.0F, 0.0F, 0.0F, 0.0F, -22.0F}, {22.0F, 0.0F, 0.0F, 0.0F, -24.0F}, {25.0F, 0.0F, 0.0F, 0.0F, 12.0F}, {32.0F, 0.0F, 0.0F, 0.0F, 12.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {20.0F, -15.0F, 0.0F, 0.0F, -5.0F}, {25.0F, 28.0F, 0.0F, 0.0F, 7.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> warden_volley() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("ring", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {32.0F, 0.0F, 720.0F, 0.0F, 0.0F}, {40.0F, 0.0F, 720.0F, 0.0F, 0.0F}});
		m.put("head", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, -18.0F, 0.0F, 0.0F, 0.0F}, {30.0F, -18.0F, 0.0F, 0.0F, 0.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("left_fist", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, 0.0F, 0.0F, -40.0F, -8.0F}, {30.0F, 0.0F, 0.0F, -40.0F, -8.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		m.put("right_fist", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {12.0F, 0.0F, 0.0F, 40.0F, -8.0F}, {30.0F, 0.0F, 0.0F, 40.0F, -8.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		return m;
	}
	private static Map<String, float[][]> warden_death() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {20.0F, 10.0F, 60.0F, 15.0F, -6.0F}, {50.0F, 40.0F, 500.0F, 30.0F, 14.0F}});
		m.put("left_fist", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {50.0F, 90.0F, 0.0F, -90.0F, 10.0F}});
		m.put("right_fist", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 0.0F}, {50.0F, -90.0F, 0.0F, 90.0F, 10.0F}});
		return m;
	}
	private static Map<String, float[][]> warden_spawn() {
		Map<String, float[][]> m = new HashMap<>();
		m.put("body", new float[][] {{0.0F, 0.0F, 0.0F, 0.0F, 20.0F}, {40.0F, 0.0F, 0.0F, 0.0F, 0.0F}});
		return m;
	}
}
