package com.simibubi.create.content.decoration.girder;

import dev.anvilcraft.lib.v2.registrum.providers.DataGenContext;
import dev.anvilcraft.lib.v2.registrum.providers.generators.RegistrumBlockModelGenerator;

import net.createmod.catnip.data.Iterate;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

public class GirderBlockStateGenerator {

	private static Identifier partialModel(DataGenContext<Block, ?> c, RegistrumBlockModelGenerator p, String... suffix) {
		StringBuilder path = new StringBuilder("block/").append(c.getName()).append("/block");
		for (String suf : suffix)
			if (!suf.isEmpty())
				path.append('_').append(suf);
		return p.modLoc(path.toString());
	}

	public static void blockStateWithShaft(DataGenContext<Block, GirderEncasedShaftBlock> c,
		RegistrumBlockModelGenerator p) {
		MultiPartGenerator builder = MultiPartGenerator.multiPart(c.get());
		Identifier baseModel = partialModel(c, p);

		builder.with(
			BlockModelGenerators.condition().term(GirderEncasedShaftBlock.HORIZONTAL_AXIS, Axis.Z),
			BlockModelGenerators.plainVariant(baseModel)
		);

		builder.with(
			BlockModelGenerators.condition().term(GirderEncasedShaftBlock.HORIZONTAL_AXIS, Axis.X),
			BlockModelGenerators.plainVariant(baseModel).with(BlockModelGenerators.Y_ROT_90)
		);

		builder.with(
			BlockModelGenerators.condition().term(GirderEncasedShaftBlock.TOP, true),
			BlockModelGenerators.plainVariant(partialModel(c, p, "top"))
		);

		builder.with(
			BlockModelGenerators.condition().term(GirderEncasedShaftBlock.BOTTOM, true),
			BlockModelGenerators.plainVariant(partialModel(c, p, "bottom"))
		);

		p.blockStateOutput.accept(builder);
	}

	public static void blockState(DataGenContext<Block, GirderBlock> c, RegistrumBlockModelGenerator p) {
		MultiPartGenerator builder = MultiPartGenerator.multiPart(c.get());

		builder.with(
			BlockModelGenerators.condition().term(GirderBlock.X, false).term(GirderBlock.Z, false),
			BlockModelGenerators.plainVariant(partialModel(c, p, "pole"))
		);

		builder.with(
			BlockModelGenerators.condition().term(GirderBlock.X, true),
			BlockModelGenerators.plainVariant(partialModel(c, p, "x"))
		);

		builder.with(
			BlockModelGenerators.condition().term(GirderBlock.Z, true),
			BlockModelGenerators.plainVariant(partialModel(c, p, "z"))
		);

		for (boolean x : Iterate.trueAndFalse) {
			builder.with(
				BlockModelGenerators.condition()
					.term(GirderBlock.TOP, true)
					.term(GirderBlock.X, x)
					.term(GirderBlock.Z, !x),
				BlockModelGenerators.plainVariant(partialModel(c, p, "top"))
			);
			builder.with(
				BlockModelGenerators.condition()
					.term(GirderBlock.BOTTOM, true)
					.term(GirderBlock.X, x)
					.term(GirderBlock.Z, !x),
				BlockModelGenerators.plainVariant(partialModel(c, p, "bottom"))
			);
		}

		builder.with(
			BlockModelGenerators.condition().term(GirderBlock.X, true).term(GirderBlock.Z, true),
			BlockModelGenerators.plainVariant(partialModel(c, p, "cross"))
		);

		p.blockStateOutput.accept(builder);
	}

}
