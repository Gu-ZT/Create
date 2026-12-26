package dev.engine_room.flywheel.api.instance;

public interface InstanceType<I extends Instance> {
	I create(InstanceHandle handle);
}
