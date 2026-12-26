package com.simibubi.create.foundation.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.model.HumanoidModel;

// MC 26.4.1: AgeableListModel was removed (replaced by RenderState/BabyModelTransform).
// Retained as a safe no-op placeholder pending removal from create.mixins.json.
@Mixin(HumanoidModel.class)
public interface AgeableListModelAccessor {
}
