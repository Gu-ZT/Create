package dev.engine_room.flywheel.api.visual;

import org.jetbrains.annotations.ApiStatus;

@ApiStatus.NonExtendable
public interface DistanceUpdateLimiter {
	boolean shouldUpdate(double distanceSquared);
}
