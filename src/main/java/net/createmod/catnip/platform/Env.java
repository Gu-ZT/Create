package net.createmod.catnip.platform;

import java.util.function.Supplier;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;

public enum Env {
	CLIENT,
	SERVER;

	public boolean isClient() {
		return this == CLIENT;
	}

	public boolean isServer() {
		return this == SERVER;
	}

	public boolean isCurrent() {
		return this == getCurrent();
	}

	public void runIfCurrent(Supplier<Runnable> toRun) {
		if (isCurrent()) {
			toRun.get().run();
		}
	}

	public static Env getCurrent() {
		return FMLLoader.getCurrent().getDist() == Dist.CLIENT ? CLIENT : SERVER;
	}
}
