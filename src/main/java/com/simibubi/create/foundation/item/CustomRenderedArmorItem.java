package com.simibubi.create.foundation.item;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public interface CustomRenderedArmorItem {
	void renderArmorPiece(
		HumanoidArmorLayer<?, ?, ?> layer,
		PoseStack poseStack,
		SubmitNodeCollector collector,
		HumanoidRenderState state,
		EquipmentSlot slot,
		int light,
		HumanoidModel<?> originalModel,
		ItemStack stack
	);
}
