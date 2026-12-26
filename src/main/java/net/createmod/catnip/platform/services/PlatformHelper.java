package net.createmod.catnip.platform.services;

import java.nio.file.Path;
import java.util.function.Supplier;

import dev.anvilcraft.lib.v2.util.DistExecutor;
import net.createmod.catnip.platform.Env;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;

public interface PlatformHelper {
	default Env getEnv() {
		return Env.getCurrent();
	}

	default boolean isDevelopmentEnvironment() {
		return !FMLLoader.getCurrent().isProduction();
	}

	default boolean isModLoaded(String modId) {
		return ModList.get().isLoaded(modId);
	}

	default Path getGameDir() {
		return FMLPaths.GAMEDIR.get();
	}

	default Path getConfigDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	default void executeOnClientOnly(Supplier<Runnable> toRun) {
		DistExecutor.run(Dist.CLIENT, toRun);
	}

	default void executeOnServerOnly(Supplier<Runnable> toRun) {
		DistExecutor.run(Dist.DEDICATED_SERVER, toRun);
	}
}
