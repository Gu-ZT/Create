package com.simibubi.create.foundation.data;

import java.util.function.Supplier;

import com.simibubi.create.AllTags.AllBlockTags;
import com.simibubi.create.Create;
import dev.anvilcraft.lib.v2.registrum.util.DataIngredient;
import dev.anvilcraft.lib.v2.registrum.util.entry.BlockEntry;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.material.MapColor;

public class MetalBarsGen {

	public static BlockEntry<IronBarsBlock> createBars(String name, boolean specialEdge,
													   Supplier<DataIngredient> ingredient, MapColor color) {
		return Create.registrate().block(name + "_bars", IronBarsBlock::new)
			.initialProperties(() -> Blocks.IRON_BARS)
			.properties(p -> p.sound(BlockSoundSets.COPPER)
				.mapColor(color))
			.tag(AllBlockTags.WRENCH_PICKUP.tag)
			.tag(AllBlockTags.FAN_TRANSPARENT.tag)
			.transform(TagGen.pickaxeOnly())
			.item()
			.build()
			.register();
	}

}
