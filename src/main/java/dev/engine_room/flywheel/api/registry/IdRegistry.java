package dev.engine_room.flywheel.api.registry;

import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.Nullable;

import net.minecraft.resources.Identifier;

@ApiStatus.NonExtendable
public interface IdRegistry<T> extends Iterable<T> {
	void register(Identifier id, T object);

	<S extends T> S registerAndGet(Identifier id, S object);

	@Nullable
	T get(Identifier id);

	@Nullable
	Identifier getId(T object);

	T getOrThrow(Identifier id);

	Identifier getIdOrThrow(T object);

	@UnmodifiableView
	Set<Identifier> getAllIds();

	@UnmodifiableView
	Collection<T> getAll();

	boolean isFrozen();

	static <T> IdRegistry<T> create() {
		return new SimpleIdRegistry<>();
	}

	final class SimpleIdRegistry<T> implements IdRegistry<T> {
		private final Map<Identifier, T> idToObject = new ConcurrentHashMap<>();
		private final Map<T, Identifier> objectToId = new ConcurrentHashMap<>();

		@Override
		public void register(Identifier id, T object) {
			Objects.requireNonNull(id, "id");
			Objects.requireNonNull(object, "object");
			idToObject.put(id, object);
			objectToId.put(object, id);
		}

		@Override
		public <S extends T> S registerAndGet(Identifier id, S object) {
			register(id, object);
			return object;
		}

		@Override
		@Nullable
		public T get(Identifier id) {
			return idToObject.get(id);
		}

		@Override
		@Nullable
		public Identifier getId(T object) {
			return objectToId.get(object);
		}

		@Override
		public T getOrThrow(Identifier id) {
			T value = idToObject.get(id);
			if (value == null) {
				throw new IllegalArgumentException("Unknown registry id: " + id);
			}
			return value;
		}

		@Override
		public Identifier getIdOrThrow(T object) {
			Identifier id = objectToId.get(object);
			if (id == null) {
				throw new IllegalArgumentException("Unregistered object: " + object);
			}
			return id;
		}

		@Override
		@UnmodifiableView
		public Set<Identifier> getAllIds() {
			return Collections.unmodifiableSet(idToObject.keySet());
		}

		@Override
		@UnmodifiableView
		public Collection<T> getAll() {
			return Collections.unmodifiableCollection(idToObject.values());
		}

		@Override
		public boolean isFrozen() {
			return false;
		}

		@Override
		public Iterator<T> iterator() {
			return getAll().iterator();
		}
	}
}
