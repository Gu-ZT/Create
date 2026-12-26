package net.createmod.ponder.api.registration;

import java.util.function.Function;

import net.minecraft.resources.Identifier;

public interface PonderSceneRegistrationHelper<T> {
	<S> PonderSceneRegistrationHelper<S> withKeyFunction(Function<S, T> keyGen);

	default void addStoryBoard(T component, Identifier schematicLocation, Object storyBoard, Identifier... tags) {}

	default void addStoryBoard(T component, String schematicPath, Object storyBoard, Identifier... tags) {}
}
