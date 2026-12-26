package net.createmod.ponder.api.registration;

import java.util.function.Function;

import net.minecraft.resources.Identifier;

public interface PonderTagRegistrationHelper<T> {
	<S> PonderTagRegistrationHelper<S> withKeyFunction(Function<S, T> keyGen);

	default MultiTagBuilder.Tag<T> addToTag(Identifier tag) {
		return new MultiTagBuilder.Tag<>() {};
	}

	default MultiTagBuilder.Component addToComponent(T component) {
		return new MultiTagBuilder.Component() {};
	}
}
