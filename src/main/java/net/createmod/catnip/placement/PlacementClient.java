package net.createmod.catnip.placement;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class PlacementClient {
	public static final Identifier PLACEMENT_INDICATOR_SHEET = Identifier.fromNamespaceAndPath("create", "textures/gui/placement_indicator_sheet.png");

	static final LerpedFloat angle = LerpedFloat.angular()
		.chase(0, 0.25f, LerpedFloat.Chaser.EXP);
	@Nullable
	static BlockPos target = null;
	@Nullable
	static BlockPos lastTarget = null;
	static int animationTick = 0;

	public static void tick() {
		setTarget(null);
		checkHelpers();

		if (target == null) {
			if (animationTick > 0)
				animationTick = Math.max(animationTick - 2, 0);
			return;
		}

		if (animationTick < 10)
			animationTick++;
	}

	private static void checkHelpers() {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel world = mc.level;
		if (world == null || !(mc.hitResult instanceof BlockHitResult ray) || mc.player == null)
			return;
		if (mc.player.isShiftKeyDown())
			return;

		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack heldItem = mc.player.getItemInHand(hand);
			List<IPlacementHelper> filteredForHeldItem = new ArrayList<>();
			for (IPlacementHelper helper : PlacementHelpers.get()) {
				if (helper.matchesItem(heldItem))
					filteredForHeldItem.add(helper);
			}
			if (filteredForHeldItem.isEmpty())
				continue;

			BlockPos pos = ray.getBlockPos();
			BlockState state = world.getBlockState(pos);
			List<IPlacementHelper> filteredForState = new ArrayList<>();
			for (IPlacementHelper helper : filteredForHeldItem) {
				if (helper.matchesState(state))
					filteredForState.add(helper);
			}
			if (filteredForState.isEmpty())
				continue;

			boolean atLeastOneMatch = false;
			for (IPlacementHelper h : filteredForState) {
				PlacementOffset offset = h.getOffset(mc.player, world, state, pos, ray, heldItem);
				if (offset.isSuccessful()) {
					h.renderAt(pos, state, ray, offset);
					setTarget(offset.getBlockPos());
					atLeastOneMatch = true;
					break;
				}
			}
			if (atLeastOneMatch)
				return;
		}
	}

	static void setTarget(@Nullable BlockPos target) {
		PlacementClient.target = target;
		if (target == null)
			return;
		if (lastTarget == null || !lastTarget.equals(target))
			lastTarget = target;
	}

	public static void renderCrosshairOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		Player player = mc.player;
		if (player != null && animationTick > 0 && lastTarget != null) {
			float screenY = graphics.guiHeight() / 2f;
			float screenX = graphics.guiWidth() / 2f;
			float progress = getCurrentAlpha();
			drawDirectionIndicator(graphics, deltaTracker, screenX, screenY, progress);
		}
	}

	public static float getCurrentAlpha() {
		return Math.min(animationTick / 10f, 1f);
	}

	private static void drawDirectionIndicator(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, float centerX, float centerY, float progress) {
		if (lastTarget == null)
			return;
		float a = progress * progress;

		Vec3 projTarget = projectToPlayerView(VecHelper.getCenterOf(lastTarget), deltaTracker.getRealtimeDeltaTicks());
		Vec3 targetVec = new Vec3(projTarget.x, projTarget.y, 0);
		if (projTarget.z > 0)
			targetVec = targetVec.reverse();

		Vec3 norm = targetVec.normalize();
		Vec3 ref = new Vec3(0, 1, 0);
		float targetAngle = AngleHelper.deg(-Math.acos(Math.clamp(norm.dot(ref), -1.0, 1.0)));
		if (norm.x < 0)
			targetAngle = 360 - targetAngle;

		if (animationTick < 10)
			angle.setValue(targetAngle);

		angle.chase(targetAngle, .25f, LerpedFloat.Chaser.EXP);
		angle.tickChaser();

		float snapSize = 22.5f;
		float snappedAngle = (snapSize * Math.round(angle.getValue(0f) / snapSize)) % 360f;
		textured(graphics, centerX, centerY, a, snappedAngle);
	}

	public static void textured(GuiGraphicsExtractor graphics, float centerX, float centerY, float alpha, float snappedAngle) {
		Matrix3x2fStack poseStack = graphics.pose();
		poseStack.pushMatrix();
		poseStack.translate(centerX, centerY);
		int index = Math.floorMod(Math.round(snappedAngle / 22.5f), 16);
		int color = ARGB.color((int) (Math.clamp(alpha, 0f, 1f) * 255f), 255, 255, 255);
		graphics.blit(GuiPipeline.TEXTURED, PLACEMENT_INDICATOR_SHEET, -8, -8, 0, index * 16, 16, 16, 16, 256, color);
		poseStack.popMatrix();
	}

	/**
	 * Legacy 1.21.1 overload kept for source compatibility during Create TrainHUD migration.
	 */
	public static void textured(PoseStack ms, float centerX, float centerY, float alpha, float snappedAngle) {
		// No-op in 26.4.1 Vulkan-safe GUI pipeline; callers should migrate to textured(GuiGraphicsExtractor, ...)
	}

	private static Vec3 projectToPlayerView(Vec3 target, float partialTicks) {
		Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
		Vec3 cameraPos = camera.position();
		Quaternionf cameraRotationConj = new Quaternionf(camera.rotation()).conjugate();

		Vector3f result3f = new Vector3f(
			(float) (cameraPos.x - target.x),
			(float) (cameraPos.y - target.y),
			(float) (cameraPos.z - target.z)
		);
		result3f.rotate(cameraRotationConj);

		Minecraft mc = Minecraft.getInstance();
		if (mc.options.bobView().get()) {
			Entity renderViewEntity = mc.getCameraEntity();
			if (renderViewEntity instanceof LocalPlayer playerEntity) {
				ClientAvatarState avatarState = playerEntity.avatarState();
				float f = avatarState.getBackwardsInterpolatedWalkDistance(partialTicks);
				float f1 = avatarState.getInterpolatedBob(partialTicks);
				Quaternionf q2 = Axis.XP.rotationDegrees(Math.abs(Mth.cos(f * (float) Math.PI - 0.2F) * f1) * 5.0F).conjugate();
				result3f.rotate(q2);
				Quaternionf q1 = Axis.ZP.rotationDegrees(Mth.sin(f * (float) Math.PI) * f1 * 3.0F).conjugate();
				result3f.rotate(q1);
				Vector3f bobTranslation = new Vector3f(
					Mth.sin(f * (float) Math.PI) * f1 * 0.5F,
					Math.abs(Mth.cos(f * (float) Math.PI) * f1),
					0.0f
				);
				result3f.add(bobTranslation);
			}
		}

		float fov = mc.options.fov().get();
		float halfHeight = (float) mc.getWindow().getGuiScaledHeight() / 2f;
		float scaleFactor = halfHeight / (result3f.z() * (float) Math.tan(Math.toRadians(fov / 2.0)));
		return new Vec3(-result3f.x() * scaleFactor, result3f.y() * scaleFactor, result3f.z());
	}
}
