package dev.engine_room.flywheel.api.visual;

import org.jetbrains.annotations.ApiStatus;

import dev.engine_room.flywheel.api.task.Plan;

public interface TickableVisual extends Visual {
	Plan<Context> planTick();

	@ApiStatus.NonExtendable
	interface Context {
	}
}
