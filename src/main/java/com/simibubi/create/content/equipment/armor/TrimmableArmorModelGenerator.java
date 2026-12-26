package com.simibubi.create.content.equipment.armor;

import java.util.Map;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumItemModelGenerator;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public class TrimmableArmorModelGenerator {
	public static <T extends BaseArmorItem> void generate(DataGenContext<Item, T> c, RegistrumItemModelGenerator p) {
		T item = c.get();
		Identifier prefix = switch (item.getType()) {
			case HELMET -> ItemModelGenerators.TRIM_PREFIX_HELMET;
			case CHESTPLATE -> ItemModelGenerators.TRIM_PREFIX_CHESTPLATE;
			case LEGGINGS -> ItemModelGenerators.TRIM_PREFIX_LEGGINGS;
			case BOOTS -> ItemModelGenerators.TRIM_PREFIX_BOOTS;
			default -> ItemModelGenerators.TRIM_PREFIX_HELMET;
		};
		p.generateTrimmableItem(item, prefix, false, Map.of());
	}
}
