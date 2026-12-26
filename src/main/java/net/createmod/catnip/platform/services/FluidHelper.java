package net.createmod.catnip.platform.services;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.render.FluidRenderHelper;
import net.createmod.catnip.render.SuperRenderTypeBuffer;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public interface FluidHelper {
	default void renderFluidBox(
		FluidStack fluidStack,
		float xMin, float yMin, float zMin,
		float xMax, float yMax, float zMax,
		OrderedSubmitNodeCollector submitNode, PoseStack ms,
		int light, boolean renderBottom, boolean invertGasses
	) {
		FluidRenderHelper.renderFluidBox(
			fluidStack, xMin, yMin, zMin, xMax, yMax, zMax,
			submitNode, ms, light, renderBottom, invertGasses
		);
	}

	default void renderFluidBox(
		FluidStack fluidStack,
		float xMin, float yMin, float zMin,
		float xMax, float yMax, float zMax,
		SuperRenderTypeBuffer buffer, PoseStack ms,
		int light, boolean renderBottom, boolean invertGasses
	) {
		FluidRenderHelper.renderFluidBox(
			fluidStack, xMin, yMin, zMin, xMax, yMax, zMax,
			buffer, ms, light, renderBottom, invertGasses
		);
	}

	default void renderFluidBox(
		FluidStack fluidStack,
		float xMin, float yMin, float zMin,
		float xMax, float yMax, float zMax,
		VertexConsumer builder, PoseStack ms,
		int light, boolean renderBottom, boolean invertGasses
	) {
		FluidRenderHelper.renderFluidBox(
			fluidStack, xMin, yMin, zMin, xMax, yMax, zMax,
			builder, ms, light, renderBottom, invertGasses
		);
	}

	default void renderFluidBox(
		Fluid fluid, int amount,
		float xMin, float yMin, float zMin,
		float xMax, float yMax, float zMax,
		OrderedSubmitNodeCollector submitNode, PoseStack ms,
		int light, boolean renderBottom, boolean invertGasses
	) {
		renderFluidBox(
			new FluidStack(fluid, amount),
			xMin, yMin, zMin, xMax, yMax, zMax,
			submitNode, ms, light, renderBottom, invertGasses
		);
	}
}
