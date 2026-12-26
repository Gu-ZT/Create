package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.item.crafting.Ingredient;

// MC 1.21.2+ / 26.4.1: Ingredient.Value was removed (Ingredient now wraps HolderSet<Item> or ICustomIngredient).
// Retained as a safe no-op placeholder pending removal from create.mixins.json.
@Mixin(Ingredient.class)
public interface Ingredient$ValueMixin {
}
