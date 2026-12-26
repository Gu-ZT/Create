package com.simibubi.create.content.equipment.armor;

import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

public class BaseArmorItem extends Item {
	protected final ArmorMaterial material;
	protected final ArmorType type;
	protected final Identifier textureLoc;

	public BaseArmorItem(ArmorMaterial armorMaterial, ArmorType type, Properties properties, Identifier textureLoc) {
		super(properties.humanoidArmor(armorMaterial, type).stacksTo(1));
		this.material = armorMaterial;
		this.type = type;
		this.textureLoc = textureLoc;
	}

	public ArmorMaterial getMaterial() {
		return material;
	}

	public ArmorType getType() {
		return type;
	}

	public EquipmentSlot getEquipmentSlot() {
		return type.getSlot();
	}

	public @Nullable Identifier getArmorTextureLocation(EquipmentSlot slot) {
		return Identifier.parse(String.format(Locale.ROOT, "%s:textures/models/armor/%s_layer_%d.png",
			textureLoc.getNamespace(), textureLoc.getPath(), slot == EquipmentSlot.LEGS ? 2 : 1));
	}
}
