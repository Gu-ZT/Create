package com.simibubi.create.foundation.utility;

import java.util.concurrent.Callable;
import java.util.function.Supplier;

import org.jetbrains.annotations.ApiStatus;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLLoader;

@ApiStatus.Internal
@Deprecated(forRemoval = true, since = "1.21")
public class DistExecutor {
	@ApiStatus.Internal
	@Deprecated(forRemoval = true, since = "1.21")
	public static <T> T unsafeCallWhenOn(Dist dist, Supplier<Callable<T>> toRun) {
		if (FMLLoader.getCurrent().getDist() == dist) {
			try {
				return toRun.get().call();
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
		return null;
	}
}
