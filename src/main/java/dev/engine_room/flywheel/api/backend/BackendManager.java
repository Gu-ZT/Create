package dev.engine_room.flywheel.api.backend;

import dev.engine_room.flywheel.api.Flywheel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LevelAccessor;

/**
 * Compatibility stub (Strategy F1): Flywheel instanced GPU backend is disabled on MC 26.4.1.
 */
public final class BackendManager {
	private static final Backend OFF = Backend.REGISTRY.registerAndGet(
			Identifier.fromNamespaceAndPath(Flywheel.ID, "off"),
			new Backend() {
				@Override
				public Engine createEngine(LevelAccessor level) {
					throw new UnsupportedOperationException("Flywheel backend is disabled.");
				}

				@Override
				public int priority() {
					return 0;
				}

				@Override
				public boolean isSupported() {
					return true;
				}
			}
	);

	private BackendManager() {
	}

	public static Backend currentBackend() {
		return OFF;
	}

	public static boolean isBackendOn() {
		return false;
	}

	public static Backend offBackend() {
		return OFF;
	}

	public static Backend defaultBackend() {
		return OFF;
	}
}
