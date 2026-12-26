package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.world.item.equipment.trim.ArmorTrim;

// MC 26.4.1: ArmorTrim is now a simple record; armor trim texture resolution moved to EquipmentLayerRenderer.
// Retained as a safe no-op placeholder pending EquipmentLayerRenderer port or removal from create.mixins.json.
@Mixin(ArmorTrim.class)
public abstract class ArmorTrimMixin {
}
