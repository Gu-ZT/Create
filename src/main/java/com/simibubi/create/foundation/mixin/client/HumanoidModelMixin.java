package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.foundation.render.PlayerSkyhookRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin<T extends HumanoidRenderState> {
	@Shadow
	@Final
	public ModelPart body;

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("RETURN"))
	private void create$afterSetupAnim(T state, CallbackInfo callbackInfo) {
		if (!(state instanceof AvatarRenderState avatarState))
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null)
			return;
		if (!(mc.level.getEntity(avatarState.id) instanceof AbstractClientPlayer player))
			return;

		PlayerSkyhookRenderer.afterSetupAnim(player, (HumanoidModel<?>) (Object) this);
	}

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("HEAD"))
	private void create$beforeSetupAnim(T state, CallbackInfo callbackInfo) {
		if (!(state instanceof AvatarRenderState avatarState))
			return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null)
			return;
		if (!(mc.level.getEntity(avatarState.id) instanceof AbstractClientPlayer player))
			return;

		PlayerSkyhookRenderer.beforeSetupAnim(player, (HumanoidModel<?>) (Object) this);
	}
}
