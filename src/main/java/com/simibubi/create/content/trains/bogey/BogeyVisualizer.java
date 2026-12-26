package com.simibubi.create.content.trains.bogey;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;

@FunctionalInterface
public interface BogeyVisualizer {
	@Nullable
	BogeyVisual createVisual(VisualizationContext ctx, float partialTick, boolean inContraption);
}
