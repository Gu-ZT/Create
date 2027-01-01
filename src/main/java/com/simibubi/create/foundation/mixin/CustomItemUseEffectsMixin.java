package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.foundation.item.CustomUseEffectsItem;

import net.createmod.catnip.data.TriState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Mixin(LivingEntity.class)
public abstract class CustomItemUseEffectsMixin extends Entity {
	private CustomItemUseEffectsMixin(EntityType<?> entityType, Level level) {
		super(entityType, level);
	}

	@Inject(
		method = "updateUsingItem(Lnet/minecraft/world/item/ItemStack;)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/item/ItemStack;onUseTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)V"
		)
	)
	private void create$onUpdateUsingItem(ItemStack stack, CallbackInfo ci) {
		Item item = stack.getItem();
		if (!(item instanceof CustomUseEffectsItem handler))
			return;

		LivingEntity self = (LivingEntity) (Object) this;
		TriState shouldTrigger = handler.shouldTriggerUseEffects(stack, self);
		if (shouldTrigger == TriState.FALSE)
			return;
		if (shouldTrigger == TriState.DEFAULT) {
			int remaining = self.getUseItemRemainingTicks();
			int duration = stack.getUseDuration(self);
			if (remaining > duration - 7 || remaining % 4 != 0)
				return;
		}
		handler.triggerUseEffects(stack, self, 5, random);
	}
}
