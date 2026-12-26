package dev.engine_room.flywheel.api.model;

@FunctionalInterface
public interface IndexSequence {
	void fill(long ptr, int count);
}
