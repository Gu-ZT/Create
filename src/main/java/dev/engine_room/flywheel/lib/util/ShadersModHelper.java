package dev.engine_room.flywheel.lib.util;

import dev.anvilcraft.lib.v2.rendering.integration.IrisSupport;

public final class ShadersModHelper {
	public static final boolean IS_IRIS_LOADED = detectIris();
	public static final boolean IS_OPTIFINE_INSTALLED = false;

	private ShadersModHelper() {
	}

	private static boolean detectIris() {
		try {
			return IrisSupport.isIrisPresent();
		} catch (Throwable ignored) {
			return false;
		}
	}

	public static boolean isShaderPackInUse() {
		if (!IS_IRIS_LOADED) {
			return false;
		}
		try {
			return IrisSupport.isShaderEnabled();
		} catch (Throwable ignored) {
			return false;
		}
	}

	public static boolean isRenderingShadowPass() {
		return false;
	}
}
