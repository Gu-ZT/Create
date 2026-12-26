package dev.engine_room.flywheel.api.visualization;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface VisualManager<T> {
	int visualCount();

	void queueAdd(T obj);

	void queueRemove(T obj);

	void queueUpdate(T obj);
}
