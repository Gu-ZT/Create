package com.simibubi.create.foundation.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.core.dispenser.ShootProjectileDispenseBehavior;

// MC 26.4.1: ProjectileDispenseBehavior was replaced by ShootProjectileDispenseBehavior (a public record).
// Retained as a safe no-op placeholder pending removal from create.mixins.json.
@Mixin(ShootProjectileDispenseBehavior.class)
public interface ProjectileDispenseBehaviorAccessor {
}
