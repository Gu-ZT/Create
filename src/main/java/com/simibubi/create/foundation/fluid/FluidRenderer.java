package com.simibubi.create.foundation.fluid;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.fluids.potion.PotionFluid;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.FluidRenderHelper;
import net.createmod.catnip.render.PonderRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidRenderer {

	public static void renderFluidStream(
		FluidStack fluidStack,
		Direction direction,
		float radius,
		float progress,
		boolean inbound,
		SubmitNodeCollector collector,
		PoseStack ms,
		int light
	) {
		renderFluidStream(fluidStack, direction, radius, progress, inbound, (OrderedSubmitNodeCollector) collector, ms, light);
	}

	public static void renderFluidStream(
		FluidStack fluidStack,
		Direction direction,
		float radius,
		float progress,
		boolean inbound,
		OrderedSubmitNodeCollector collector,
		PoseStack ms,
		int light
	) {
		if (fluidStack.isEmpty())
			return;
		collector.submitCustomGeometry(ms, PonderRenderTypes.fluid(), (pose, vc) -> {
			PoseStack local = new PoseStack();
			local.last().set(pose);
			renderFluidStream(fluidStack, direction, radius, progress, inbound, vc, local, light);
		});
	}

	public static void renderFluidStream(
		FluidStack fluidStack,
		Direction direction,
		float radius,
		float progress,
		boolean inbound,
		VertexConsumer builder,
		PoseStack ms,
		int light
	) {
		if (fluidStack.isEmpty())
			return;
		Fluid fluid = fluidStack.getFluid();
		FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.defaultFluidState());
		TextureAtlasSprite flowTexture = model.flowingMaterial().sprite();
		TextureAtlasSprite stillTexture = model.stillMaterial().sprite();

		int color = fluid instanceof PotionFluid ? PotionFluid.getTintColor(fluidStack) : 0xFFFFFFFF;
		int blockLightIn = (light >> 4) & 0xF;
		int luminosity = Math.max(blockLightIn, fluid.getExtendedProperties().getLightEmission());
		light = (light & 0xF00000) | (luminosity << 4);

		if (inbound)
			direction = direction.getOpposite();

		var msr = TransformStack.of(ms);
		ms.pushPose();
		msr.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(direction))
			.rotateXDegrees(direction == Direction.UP ? 180 : direction == Direction.DOWN ? 0 : 270)
			.uncenter();
		ms.translate(.5, 0, .5);

		float h = radius;
		float hMin = -radius;
		float hMax = radius;
		float y = inbound ? 1 : .5f;
		float yMin = y - Math.clamp(progress * .5f, 0, 1);
		float yMax = y;

		for (int i = 0; i < 4; i++) {
			ms.pushPose();
			renderFlowingTiledFace(Direction.SOUTH, hMin, yMin, hMax, yMax, h, builder, ms, light, color, flowTexture);
			ms.popPose();
			msr.rotateYDegrees(90);
		}

		if (progress != 1)
			FluidRenderHelper.renderStillTiledFace(Direction.DOWN, hMin, hMin, hMax, hMax, yMin, builder, ms.last(), light, color, stillTexture);

		ms.popPose();
	}

	public static void renderFlowingTiledFace(
		Direction dir,
		float left,
		float down,
		float right,
		float up,
		float depth,
		VertexConsumer builder,
		PoseStack ms,
		int light,
		int color,
		TextureAtlasSprite texture
	) {
		FluidRenderHelper.renderTiledFace(dir, left, down, right, up, depth, builder, ms.last(), light, color, texture, 0.5f);
	}
}
