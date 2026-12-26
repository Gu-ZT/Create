package com.simibubi.create.foundation.item;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * In MC 26.4.1 armor textures are resolved via {@code EquipmentAsset} data-driven layers;
 * this interface remains for Create's custom layered armor items (Diving/Netherite armor).
 */
public interface LayeredArmorItem extends CustomRenderedArmorItem {
	@Override
	default void renderArmorPiece(
		HumanoidArmorLayer<?, ?, ?> layer,
		PoseStack poseStack,
		SubmitNodeCollector collector,
		HumanoidRenderState state,
		EquipmentSlot slot,
		int light,
		HumanoidModel<?> originalModel,
		ItemStack stack
	) {
		// Standard EquipmentAsset layer rendering handles armor models in MC 26.4.1
	}

	String getArmorTextureLocation(LivingEntity entity, EquipmentSlot slot, ItemStack stack, int layer);
}
