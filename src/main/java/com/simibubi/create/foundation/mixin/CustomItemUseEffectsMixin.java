package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.entity.LivingEntity;

// MC 26.4.1: LivingEntity#shouldTriggerItemUseEffects and triggerItemUseEffects were removed in favor of Consumable components.
// Retained as a safe no-op placeholder pending Consumable integration or removal from create.mixins.json.
@Mixin(LivingEntity.class)
public abstract class CustomItemUseEffectsMixin {
}
