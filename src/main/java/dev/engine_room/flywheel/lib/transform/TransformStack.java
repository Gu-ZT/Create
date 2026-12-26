package dev.engine_room.flywheel.lib.transform;

import com.mojang.blaze3d.vertex.PoseStack;

public interface TransformStack<Self extends TransformStack<Self>> extends Transform<Self> {
	static PoseTransformStack of(PoseStack stack) {
		return new PoseTransformStack(stack);
	}

	Self pushPose();

	Self popPose();
}
