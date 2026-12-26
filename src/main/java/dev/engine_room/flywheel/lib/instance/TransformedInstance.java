package dev.engine_room.flywheel.lib.instance;

import org.joml.AxisAngle4f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.InstanceHandle;
import dev.engine_room.flywheel.api.instance.InstanceType;
import dev.engine_room.flywheel.lib.transform.Affine;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;

public class TransformedInstance implements Instance, FlatLit, Affine<TransformedInstance> {
	protected final InstanceType<?> type;
	protected final InstanceHandle handle;

	public final Matrix4f pose = new Matrix4f();
	public byte red = (byte) 0xFF;
	public byte green = (byte) 0xFF;
	public byte blue = (byte) 0xFF;
	public byte alpha = (byte) 0xFF;
	public int light = 0;
	public int overlay = OverlayTexture.NO_OVERLAY;

	public TransformedInstance(InstanceType<? extends TransformedInstance> type, InstanceHandle handle) {
		this.type = type;
		this.handle = handle;
	}

	@Override
	public final InstanceType<?> type() {
		return type;
	}

	@Override
	public final InstanceHandle handle() {
		return handle;
	}

	@Override
	public final void setChanged() {
		handle.setChanged();
	}

	@Override
	public final void delete() {
		handle.setDeleted();
	}

	@Override
	public final void setVisible(boolean visible) {
		handle.setVisible(visible);
	}

	public TransformedInstance colorArgb(int argb) {
		return color(ARGB.red(argb), ARGB.green(argb), ARGB.blue(argb), ARGB.alpha(argb));
	}

	public TransformedInstance colorRgb(int rgb) {
		return color(ARGB.red(rgb), ARGB.green(rgb), ARGB.blue(rgb));
	}

	public TransformedInstance color(int red, int green, int blue, int alpha) {
		return color((byte) red, (byte) green, (byte) blue, (byte) alpha);
	}

	public TransformedInstance color(int red, int green, int blue) {
		return color((byte) red, (byte) green, (byte) blue);
	}

	public TransformedInstance color(byte red, byte green, byte blue, byte alpha) {
		this.red = red;
		this.green = green;
		this.blue = blue;
		this.alpha = alpha;
		return this;
	}

	public TransformedInstance color(byte red, byte green, byte blue) {
		this.red = red;
		this.green = green;
		this.blue = blue;
		return this;
	}

	public TransformedInstance color(float red, float green, float blue, float alpha) {
		return color((byte) (red * 255f), (byte) (green * 255f), (byte) (blue * 255f), (byte) (alpha * 255f));
	}

	public TransformedInstance color(float red, float green, float blue) {
		return color((byte) (red * 255f), (byte) (green * 255f), (byte) (blue * 255f));
	}

	@Override
	public TransformedInstance light(int light) {
		this.light = light;
		return this;
	}

	public TransformedInstance overlay(int overlay) {
		this.overlay = overlay;
		return this;
	}

	@Override
	public TransformedInstance translate(float x, float y, float z) {
		pose.translate(x, y, z);
		return this;
	}

	@Override
	public TransformedInstance rotate(Quaternionfc quaternion) {
		pose.rotate(quaternion);
		return this;
	}

	@Override
	public TransformedInstance scale(float x, float y, float z) {
		pose.scale(x, y, z);
		return this;
	}

	public TransformedInstance mul(Matrix4fc other) {
		pose.mul(other);
		return this;
	}

	public TransformedInstance mul(PoseStack.Pose other) {
		return mul(other.pose());
	}

	public TransformedInstance mul(PoseStack stack) {
		return mul(stack.last());
	}

	public TransformedInstance setTransform(Matrix4fc pose) {
		this.pose.set(pose);
		return this;
	}

	public TransformedInstance setTransform(PoseStack.Pose pose) {
		this.pose.set(pose.pose());
		return this;
	}

	public TransformedInstance setTransform(PoseStack stack) {
		return setTransform(stack.last());
	}

	public TransformedInstance setIdentityTransform() {
		pose.identity();
		return this;
	}

	public TransformedInstance setZeroTransform() {
		pose.zero();
		return this;
	}

	@Override
	public TransformedInstance rotateAround(Quaternionfc quaternion, float x, float y, float z) {
		pose.rotateAround(quaternion, x, y, z);
		return this;
	}

	@Override
	public TransformedInstance rotateCentered(float radians, float axisX, float axisY, float axisZ) {
		pose.translate(Affine.CENTER, Affine.CENTER, Affine.CENTER)
				.rotate(radians, axisX, axisY, axisZ)
				.translate(-Affine.CENTER, -Affine.CENTER, -Affine.CENTER);
		return this;
	}

	@Override
	public TransformedInstance rotateXCentered(float radians) {
		pose.translate(Affine.CENTER, Affine.CENTER, Affine.CENTER)
				.rotateX(radians)
				.translate(-Affine.CENTER, -Affine.CENTER, -Affine.CENTER);
		return this;
	}

	@Override
	public TransformedInstance rotateYCentered(float radians) {
		pose.translate(Affine.CENTER, Affine.CENTER, Affine.CENTER)
				.rotateY(radians)
				.translate(-Affine.CENTER, -Affine.CENTER, -Affine.CENTER);
		return this;
	}

	@Override
	public TransformedInstance rotateZCentered(float radians) {
		pose.translate(Affine.CENTER, Affine.CENTER, Affine.CENTER)
				.rotateZ(radians)
				.translate(-Affine.CENTER, -Affine.CENTER, -Affine.CENTER);
		return this;
	}

	@Override
	public TransformedInstance rotate(float radians, float axisX, float axisY, float axisZ) {
		pose.rotate(radians, axisX, axisY, axisZ);
		return this;
	}

	@Override
	public TransformedInstance rotate(AxisAngle4f axisAngle) {
		pose.rotate(axisAngle);
		return this;
	}

	@Override
	public TransformedInstance rotateX(float radians) {
		pose.rotateX(radians);
		return this;
	}

	@Override
	public TransformedInstance rotateY(float radians) {
		pose.rotateY(radians);
		return this;
	}

	@Override
	public TransformedInstance rotateZ(float radians) {
		pose.rotateZ(radians);
		return this;
	}
}
