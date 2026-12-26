package com.simibubi.create.foundation.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;

// MC 26.4.1: ARMOR_LOCATION_CACHE/innerModel/outerModel/setPartVisibility were removed from HumanoidArmorLayer.
// Retained as a safe no-op placeholder pending removal from create.mixins.json.
@Mixin(HumanoidArmorLayer.class)
public interface HumanoidArmorLayerAccessor {
}
