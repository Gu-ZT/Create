package dev.engine_room.flywheel.api.visual;

import org.jetbrains.annotations.ApiStatus;
import org.joml.FrustumIntersection;

import dev.engine_room.flywheel.api.task.Plan;
import net.minecraft.client.renderer.state.level.CameraRenderState;

public interface DynamicVisual extends Visual {
	Plan<Context> planFrame();

	@ApiStatus.NonExtendable
	interface Context {
		CameraRenderState cameraRenderState();

		FrustumIntersection frustum();

		float partialTick();

		DistanceUpdateLimiter limiter();
	}
}
