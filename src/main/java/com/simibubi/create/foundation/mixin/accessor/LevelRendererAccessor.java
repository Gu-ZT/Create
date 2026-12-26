package com.simibubi.create.foundation.mixin.accessor;

import net.minecraft.client.renderer.LevelRenderer;

import org.spongepowered.asm.mixin.Mixin;

// MC 26.4.1: cullingFrustum and capturedFrustum moved to Camera with public getters (Camera#getCullFrustum, Camera#getCapturedFrustum).
// Retained as a safe no-op placeholder pending removal from create.mixins.json.
@Mixin(LevelRenderer.class)
public interface LevelRendererAccessor {
}
