package net.createmod.ponder.api.registration;

import net.minecraft.resources.Identifier;

public abstract class MultiTagBuilder {
	public interface Tag<T> {
		default Tag<T> add(T component) {
			return this;
		}
	}

	public interface Component {
		default Component add(Identifier tag) {
			return this;
		}
	}
}
