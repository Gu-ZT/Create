package com.simibubi.create.api.registrate;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.impl.registrate.CreateRegistrateRegistrationCallbackImpl;

import dev.anvilcraft.lib.v2.util.nullness.NonNullConsumer;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Register a callback for when an entry is added to any {@link CreateRegistrate} instance
 */
public class CreateRegistrateRegistrationCallback {
	public static <R, T extends R> void register(ResourceKey<? extends Registry<R>> registry, Identifier id, NonNullConsumer<? super T> callback) {
		CreateRegistrateRegistrationCallbackImpl.<R, T>register(registry, id, callback);
	}

	public static void provideRegistrate(CreateRegistrate registrate) {
		CreateRegistrateRegistrationCallbackImpl.provideRegistrate(registrate);
	}

	private CreateRegistrateRegistrationCallback() {
		throw new AssertionError("This class should not be instantiated");
	}
}
