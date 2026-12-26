package dev.engine_room.flywheel.lib.visualization;

import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.api.visual.BlockEntityVisual;
import dev.engine_room.flywheel.api.visualization.BlockEntityVisualizer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class SimpleBlockEntityVisualizer<T extends BlockEntity> implements BlockEntityVisualizer<T> {
	@Nullable
	private final Factory<T> visualFactory;
	private final Predicate<T> skipVanillaRender;

	public SimpleBlockEntityVisualizer(@Nullable Factory<T> visualFactory, Predicate<T> skipVanillaRender) {
		this.visualFactory = visualFactory;
		this.skipVanillaRender = skipVanillaRender;
	}

	@Override
	public BlockEntityVisual<? super T> createVisual(VisualizationContext ctx, T blockEntity, float partialTick) {
		if (visualFactory == null) {
			throw new UnsupportedOperationException("Flywheel visualization is disabled.");
		}
		return visualFactory.create(ctx, blockEntity, partialTick);
	}

	@Override
	public boolean skipVanillaRender(T blockEntity) {
		return false;
	}

	public static <T extends BlockEntity> Builder<T> builder(BlockEntityType<T> type) {
		return new Builder<>(type);
	}

	@FunctionalInterface
	public interface Factory<T extends BlockEntity> {
		BlockEntityVisual<? super T> create(VisualizationContext ctx, T blockEntity, float partialTick);
	}

	public static final class Builder<T extends BlockEntity> {
		@SuppressWarnings("unused")
		private final BlockEntityType<T> type;
		@Nullable
		private Factory<T> visualFactory;
		@Nullable
		private Predicate<T> skipVanillaRender;

		public Builder(BlockEntityType<T> type) {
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
			this.skipVanillaRender = blockEntity -> false;
			return this;
		}

		public SimpleBlockEntityVisualizer<T> apply() {
			Predicate<T> predicate = skipVanillaRender != null ? skipVanillaRender : blockEntity -> false;
			return new SimpleBlockEntityVisualizer<>(visualFactory, predicate);
		}
	}
}
