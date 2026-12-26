package dev.engine_room.flywheel.api.instance;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.api.backend.BackendImplemented;

@BackendImplemented
public interface Instancer<I extends Instance> {
	I createInstance();

	default void createInstances(I[] arr) {
		for (int i = 0; i < arr.length; i++) {
			arr[i] = createInstance();
		}
	}

	void stealInstance(@Nullable I instance);
}
