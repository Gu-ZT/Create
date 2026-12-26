package com.simibubi.create.foundation.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.item.crafting.BrewingRecipe;

// MC 26.4.1: PotionBrewing was removed (brewing is now data-driven via BrewingRecipe).
// Retained as a safe no-op placeholder pending removal from create.mixins.json.
@Mixin(BrewingRecipe.class)
public interface PotionBrewingAccessor {
}
