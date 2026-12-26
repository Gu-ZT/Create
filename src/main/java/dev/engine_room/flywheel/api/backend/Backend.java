package dev.engine_room.flywheel.api.backend;

import dev.engine_room.flywheel.api.registry.IdRegistry;
import net.minecraft.world.level.LevelAccessor;

@BackendImplemented
public interface Backend {
	IdRegistry<Backend> REGISTRY = IdRegistry.create();

	Engine createEngine(LevelAccessor level);

	int priority();

	boolean isSupported();
}
