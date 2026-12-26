package com.simibubi.create.foundation.render;

import java.util.function.BiFunction;
import java.util.function.Function;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public class RenderTypes {

	private static final RenderType ENTITY_SOLID_BLOCK_MIPPED =
		net.minecraft.client.renderer.rendertype.RenderTypes.entitySolid(TextureAtlas.LOCATION_BLOCKS);

	private static final RenderType ENTITY_CUTOUT_BLOCK_MIPPED =
		net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS);

	private static final RenderType ENTITY_TRANSLUCENT_BLOCK_MIPPED =
		net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS);

	private static final RenderType ADDITIVE =
		net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucentEmissive(TextureAtlas.LOCATION_BLOCKS);

	private static final RenderType ITEM_GLOWING_SOLID =
		net.minecraft.client.renderer.rendertype.RenderTypes.entitySolid(TextureAtlas.LOCATION_BLOCKS);

	private static final RenderType ITEM_GLOWING_TRANSLUCENT =
		net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);

	private static final Function<Identifier, RenderType> CHAIN = Util.memoize(
		location -> net.minecraft.client.renderer.rendertype.RenderTypes.entityCutoutCull(location)
	);

	public static final BiFunction<Identifier, Boolean, RenderType> TRAIN_MAP = Util.memoize(RenderTypes::getTrainMap);

	private static RenderType getTrainMap(Identifier locationIn, boolean linearFiltering) {
		return net.minecraft.client.renderer.rendertype.RenderTypes.text(locationIn);
	}

	public static RenderType entitySolidBlockMipped() {
		return ENTITY_SOLID_BLOCK_MIPPED;
	}

	public static RenderType entityCutoutBlockMipped() {
		return ENTITY_CUTOUT_BLOCK_MIPPED;
	}

	public static RenderType entityTranslucentBlockMipped() {
		return ENTITY_TRANSLUCENT_BLOCK_MIPPED;
	}

	public static RenderType additive() {
		return ADDITIVE;
	}

	public static RenderType itemGlowingSolid() {
		return ITEM_GLOWING_SOLID;
	}

	public static RenderType itemGlowingTranslucent() {
		return ITEM_GLOWING_TRANSLUCENT;
	}

	public static RenderType chain(Identifier pLocation) {
		return CHAIN.apply(pLocation);
	}

	private RenderTypes() {
	}
}
