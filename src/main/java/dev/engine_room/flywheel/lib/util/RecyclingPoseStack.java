package dev.engine_room.flywheel.lib.util;

import com.mojang.blaze3d.vertex.PoseStack;

/**
 * In MC 26.4+, {@link PoseStack} already recycles internal {@link PoseStack.Pose} entries.
 * This subclass preserves API compatibility with Flywheel call sites.
 */
public class RecyclingPoseStack extends PoseStack {
	public RecyclingPoseStack() {
		super();
	}
}
