package com.simibubi.create.content.equipment.blueprint;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.equipment.blueprint.BlueprintEntity.BlueprintSection;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public class BlueprintRenderer extends EntityRenderer<BlueprintEntity, BlueprintRenderer.BlueprintRenderState> {

	private final ItemModelResolver itemModelResolver;

	public BlueprintRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.itemModelResolver = context.getItemModelResolver();
	}

	@Override
	public BlueprintRenderState createRenderState() {
		return new BlueprintRenderState();
	}

	@Override
	public void extractRenderState(BlueprintEntity entity, BlueprintRenderState state, float pt) {
		super.extractRenderState(entity, state, pt);
		state.size = entity.size;
		state.xRot = entity.getXRot();
		state.yRot = entity.getYRot();
		state.sections.clear();
		for (int x = 0; x < entity.size; x++) {
			for (int y = 0; y < entity.size; y++) {
				BlueprintSection section = entity.getSection(x * entity.size + y);
				Couple<ItemStack> displayItems = section.getDisplayItems();
				ItemStackRenderState primary = new ItemStackRenderState();
				ItemStackRenderState secondary = new ItemStackRenderState();
				if (!displayItems.getFirst().isEmpty())
					itemModelResolver.updateForNonLiving(primary, displayItems.getFirst(), ItemDisplayContext.GUI, entity);
				if (!displayItems.getSecond().isEmpty())
					itemModelResolver.updateForNonLiving(secondary, displayItems.getSecond(), ItemDisplayContext.GUI, entity);
				state.sections.add(Couple.create(primary, secondary));
			}
		}
	}

	@Override
	public void submit(BlueprintRenderState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		float yaw = state.yRot;
		int light = state.lightCoords;
		PartialModel partialModel = state.size == 3 ? AllPartialModels.CRAFTING_BLUEPRINT_3x3
			: state.size == 2 ? AllPartialModels.CRAFTING_BLUEPRINT_2x2 : AllPartialModels.CRAFTING_BLUEPRINT_1x1;
		SuperByteBuffer sbb = CachedBuffers.partial(partialModel, Blocks.AIR.defaultBlockState());
		sbb.rotateYDegrees(-yaw)
			.rotateXDegrees(90.0F + state.xRot)
			.translate(-.5, -1 / 32f, -.5);
		if (state.size == 2)
			sbb.translate(.5, 0, -.5);

		sbb.disableDiffuse()
			.light(light)
			.submitInto(ms, collector, Sheets.cutoutBlockItemSheet());
		super.submit(state, ms, collector, camera);

		ms.pushPose();

		float fakeNormalXRotation = -15;
		int bl = light >> 4 & 0xf;
		int sl = light >> 20 & 0xf;
		boolean vertical = state.xRot != 0;
		if (state.xRot == -90)
			fakeNormalXRotation = -45;
		else if (state.xRot == 90 || yaw % 180 != 0) {
			bl /= 1.35;
			sl /= 1.35;
		}
		int itemLight = Mth.floor(sl + .5) << 20 | (Mth.floor(bl + .5) & 0xf) << 4;

		TransformStack.of(ms)
			.rotateYDegrees(vertical ? 0 : -yaw)
			.rotateXDegrees(fakeNormalXRotation);
		Matrix3f copy = new Matrix3f(ms.last()
			.normal());

		ms.popPose();
		ms.pushPose();

		TransformStack.of(ms)
			.rotateYDegrees(-yaw)
			.rotateXDegrees(state.xRot)
			.translate(0, 0, 1 / 32f + .001);

		if (state.size == 3)
			ms.translate(-1, -1, 0);

		PoseStack squashedMS = new PoseStack();
		squashedMS.last()
			.pose()
			.mul(ms.last()
				.pose());

		int idx = 0;
		for (int x = 0; x < state.size; x++) {
			squashedMS.pushPose();
			for (int y = 0; y < state.size; y++) {
				if (idx >= state.sections.size())
					break;
				Couple<ItemStackRenderState> displayItems = state.sections.get(idx++);
				squashedMS.pushPose();
				squashedMS.scale(.5f, .5f, 1 / 1024f);
				displayItems.forEachWithContext((itemState, primary) -> {
					if (itemState.isEmpty())
						return;

					squashedMS.pushPose();
					if (!primary) {
						squashedMS.translate(0.325f, -0.325f, 1);
						squashedMS.scale(.625f, .625f, 1);
					}

					squashedMS.last()
						.normal()
						.set(copy);

					itemState.submit(squashedMS, collector, itemLight, OverlayTexture.NO_OVERLAY, state.outlineColor);
					squashedMS.popPose();
				});
				squashedMS.popPose();
				squashedMS.translate(1, 0, 0);
			}
			squashedMS.popPose();
			squashedMS.translate(0, 1, 0);
		}

		ms.popPose();
	}

	public static class BlueprintRenderState extends EntityRenderState {
		public int size = 1;
		public float xRot;
		public float yRot;
		public final List<Couple<ItemStackRenderState>> sections = new ArrayList<>();
	}

}
