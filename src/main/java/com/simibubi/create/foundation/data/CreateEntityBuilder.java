package com.simibubi.create.foundation.data;

import java.util.function.Predicate;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dev.anvilcraft.lib.v2.registrum.AbstractRegistrum;
import dev.anvilcraft.lib.v2.registrum.builders.BuilderCallback;
import dev.anvilcraft.lib.v2.registrum.builders.EntityBuilder;
import dev.anvilcraft.lib.v2.util.DistExecutor;
import dev.anvilcraft.lib.v2.util.nullness.NonNullSupplier;
import dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.api.distmarker.Dist;

public class CreateEntityBuilder<T extends Entity, P> extends EntityBuilder<T, P> {

	@Nullable
	private NonNullSupplier<SimpleEntityVisualizer.Factory<T>> visualFactory;
	private Predicate<@NotNull T> renderNormally;

	public static <T extends Entity, P> CreateEntityBuilder<T, P> create(
		AbstractRegistrum<?> owner,
		P parent,
		String name,
		BuilderCallback callback,
		EntityType.EntityFactory<T> factory,
		MobCategory classification
	) {
		CreateEntityBuilder<T, P> builder = new CreateEntityBuilder<>(owner, parent, name, callback, factory, classification);
		builder.defaultLang();
		return builder;
	}

	public CreateEntityBuilder(
		AbstractRegistrum<?> owner,
		P parent,
		String name,
		BuilderCallback callback,
		EntityType.EntityFactory<T> factory,
		MobCategory classification
	) {
		super(owner, parent, name, callback, factory, classification);
	}

	// Strategy F1: Keep Flywheel visual(...) builder overloads as no-ops for source compatibility
	public CreateEntityBuilder<T, P> visual(NonNullSupplier<SimpleEntityVisualizer.Factory<T>> visualFactory) {
		return visual(visualFactory, true);
	}

	public CreateEntityBuilder<T, P> visual(NonNullSupplier<SimpleEntityVisualizer.Factory<T>> visualFactory, boolean renderNormally) {
		return visual(visualFactory, entity -> renderNormally);
	}

	public CreateEntityBuilder<T, P> visual(NonNullSupplier<SimpleEntityVisualizer.Factory<T>> visualFactory, Predicate<@NotNull T> renderNormally) {
		if (this.visualFactory == null) {
			DistExecutor.run(Dist.CLIENT, () -> this::registerVisualizer);
		}
		this.visualFactory = visualFactory;
		this.renderNormally = renderNormally;
		return this;
	}

	protected void registerVisualizer() {
		this.onRegister(type -> {
			if (this.visualFactory != null) {
				SimpleEntityVisualizer.builder(type)
					.factory(this.visualFactory.get())
					.skipVanillaRender(entity -> !this.renderNormally.test(entity))
					.apply();
			}
		});
	}
}
