package dev.engine_room.flywheel.lib.transform;

import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

import com.mojang.blaze3d.vertex.PoseStack;

/**
 * A standalone matrix transform stack implementing {@link TransformStack}.
 */
public final class MatrixTransformStack implements TransformStack<MatrixTransformStack> {
	private final PoseStack stack;

	public MatrixTransformStack() {
		this(new PoseStack());
	}

	public MatrixTransformStack(PoseStack stack) {
		this.stack = stack;
	}

	public static PoseTransformStack of(PoseStack stack) {
		return TransformStack.of(stack);
	}

	@Override
	public MatrixTransformStack pushPose() {
		stack.pushPose();
		return this;
	}

	@Override
	public MatrixTransformStack popPose() {
		stack.popPose();
		return this;
	}

	@Override
	public MatrixTransformStack mulPose(Matrix4fc pose) {
		stack.last().pose().mul(pose);
		return this;
	}

	@Override
	public MatrixTransformStack mulNormal(Matrix3fc normal) {
		stack.last().normal().mul(normal);
		return this;
	}

	@Override
	public MatrixTransformStack rotateAround(Quaternionfc quaternion, float x, float y, float z) {
		PoseStack.Pose pose = stack.last();
		pose.pose().rotateAround(quaternion, x, y, z);
		pose.normal().rotate(quaternion);
		return this;
	}

	@Override
	public MatrixTransformStack translate(float x, float y, float z) {
		stack.translate(x, y, z);
		return this;
	}

	@Override
	public MatrixTransformStack rotate(Quaternionfc quaternion) {
		PoseStack.Pose pose = stack.last();
		pose.pose().rotate(quaternion);
		pose.normal().rotate(quaternion);
		return this;
	}

	@Override
	public MatrixTransformStack scale(float factorX, float factorY, float factorZ) {
		stack.scale(factorX, factorY, factorZ);
		return this;
	}

	public Matrix4f pose() {
		return stack.last().pose();
	}

	public Matrix3f normal() {
		return stack.last().normal();
	}

	public PoseStack unwrap() {
		return stack;
	}
}
