package com.simibubi.create.content.equipment.armor;

import java.util.EnumMap;

import org.jetbrains.annotations.ApiStatus.Internal;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.Create;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.neoforged.bus.api.IEventBus;

public class AllArmorMaterials {
	public static final ResourceKey<EquipmentAsset> COPPER_ASSET =
		ResourceKey.create(EquipmentAssets.ROOT_ID, Create.asResource("copper"));
	public static final ResourceKey<EquipmentAsset> CARDBOARD_ASSET =
		ResourceKey.create(EquipmentAssets.ROOT_ID, Create.asResource("cardboard"));
	public static final ResourceKey<EquipmentAsset> NETHERITE_DIVING_ASSET =
		ResourceKey.create(EquipmentAssets.ROOT_ID, Create.asResource("netherite_diving"));

	public static final ArmorMaterial COPPER = create(
		"copper",
		7,
		new int[] { 2, 4, 3, 1, 4 },
		7,
		AllSoundEvents.COPPER_ARMOR_EQUIP.getMainEventHolder(),
		0.0F,
		0.0F,
		ItemTags.REPAIRS_COPPER_ARMOR,
		COPPER_ASSET
	);

	public static final ArmorMaterial CARDBOARD = create(
		"cardboard",
		4,
		new int[] { 1, 1, 1, 1, 2 },
		4,
		SoundEvents.ARMOR_EQUIP_LEATHER,
		0.0F,
		0.0F,
		AllItemTags.CARDBOARD_PLATES.tag,
		CARDBOARD_ASSET
	);

	public static final ArmorMaterial NETHERITE_DIVING = create(
		"netherite_diving",
		37,
		new int[] { 3, 6, 8, 3, 11 },
		15,
		SoundEvents.ARMOR_EQUIP_NETHERITE,
		3.0F,
		0.1F,
		ItemTags.REPAIRS_NETHERITE_ARMOR,
		NETHERITE_DIVING_ASSET
	);

	private static ArmorMaterial create(
		String name,
		int durability,
		int[] defense,
		int enchantmentValue,
		Holder<SoundEvent> equipSound,
		float toughness,
		float knockbackResistance,
		TagKey<Item> repairIngredient,
		ResourceKey<EquipmentAsset> assetId
	) {
		EnumMap<ArmorType, Integer> enummap = new EnumMap<>(ArmorType.class);
		for (ArmorType type : ArmorType.values()) {
			enummap.put(type, defense[type.ordinal()]);
		}
		return new ArmorMaterial(durability, enummap, enchantmentValue, equipSound, toughness, knockbackResistance, repairIngredient, assetId);
	}

	@Internal
	public static void register(IEventBus eventBus) {
		// ArmorMaterial is no longer a registry in MC 26.4.1
	}
}
