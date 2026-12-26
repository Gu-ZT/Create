package com.simibubi.create.foundation.mixin;

import org.jetbrains.annotations.ApiStatus.ScheduledForRemoval;
import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.item.ItemStack;

// Legacy 1.20 -> 1.21 clipboard component migration scheduled for removal in 1.21.1+ port.
// Retained as a safe no-op placeholder pending removal from create.mixins.json.
@ScheduledForRemoval(inVersion = "1.21.1+ Port")
@Deprecated(since = "6.0.7", forRemoval = true)
@Mixin(ItemStack.class)
public class ItemStackMixin {
}
