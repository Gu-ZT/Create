package dev.engine_room.flywheel.lib.visualization;

import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.api.visual.EntityVisual;
import dev.engine_room.flywheel.api.visualization.EntityVisualizer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class SimpleEntityVisualizer<T extends Entity> implements EntityVisualizer<T> {
	@Nullable
	private final Factory<T> visualFactory;
	private final Predicate<T> skipVanillaRender;

	public SimpleEntityVisualizer(@Nullable Factory<T> visualFactory, Predicate<T> skipVanillaRender) {
		this.visualFactory = visualFactory;
		this.skipVanillaRender = skipVanillaRender;
	}

	@Override
	public EntityVisual<? super T> createVisual(VisualizationContext ctx, T entity, float partialTick) {
		if (visualFactory == null) {
			throw new UnsupportedOperationException("Flywheel visualization is disabled.");
		}
		return visualFactory.create(ctx, entity, partialTick);
	}

	@Override
	public boolean skipVanillaRender(T entity) {
		return false;
	}

	public static <T extends Entity> Builder<T> builder(EntityType<T> type) {
		return new Builder<>(type);
	}

	@FunctionalInterface
	public interface Factory<T extends Entity> {
		EntityVisual<? super T> create(VisualizationContext ctx, T entity, float partialTick);
	}

	public static final class Builder<T extends Entity> {
		@SuppressWarnings("unused")
		private final EntityType<T> type;
		@Nullable
		private Factory<T> visualFactory;
		@Nullable
		private Predicate<T> skipVanillaRender;

		public Builder(EntityType<T> type) {
			this.type = type;
		}

		public Builder<T> factory(Factory<T> visualFactory) {
			this.visualFactory = visualFactory;
			return this;
		}

		public Builder<T> skipVanillaRender(Predicate<T> skipVanillaRender) {
			this.skipVanillaRender = skipVanillaRender;
			return this;
		}

		public Builder<T> neverSkipVanillaRender() {
			this.skipVanillaRender = entity -> false;
			return this;
		}

		public SimpleEntityVisualizer<T> apply() {
			Predicate<T> predicate = skipVanillaRender != null ? skipVanillaRender : entity -> false;
			return new SimpleEntityVisualizer<>(visualFactory, predicate);
		}
	}
}
