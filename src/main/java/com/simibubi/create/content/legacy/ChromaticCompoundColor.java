package com.simibubi.create.content.legacy;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ChromaticCompoundColor implements ItemTintSource {

	public static final MapCodec<ChromaticCompoundColor> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		Codec.INT.optionalFieldOf("layer", 0).forGetter(c -> c.layer)
	).apply(instance, ChromaticCompoundColor::new));

	private final int layer;

	public ChromaticCompoundColor() {
		this(0);
	}

	public ChromaticCompoundColor(int layer) {
		this.layer = layer;
	}

	public int getColor(ItemStack stack, int layer) {
		Minecraft mc = Minecraft.getInstance();
		float pt = AnimationTickHolder.getPartialTicks();
		float yRot = mc.player != null ? mc.player.getViewYRot(pt) : 0f;
		float progress = (float) (yRot / 180 * Math.PI) + (AnimationTickHolder.getRenderTime() / 10f);
		if (layer == 0)
			return Color.mixColors(
				ARGB.color(110, 87, 115),
				ARGB.color(107, 48, 116),
				(Mth.sin(progress) + 1) / 2
			);
		if (layer == 1)
			return Color.mixColors(
				ARGB.color(212, 93, 121),
				ARGB.color(110, 87, 115),
				(Mth.sin((float) (progress + Math.PI)) + 1) / 2
			);
		if (layer == 2)
			return Color.mixColors(
				ARGB.color(234, 144, 133),
				ARGB.color(212, 93, 121),
				(Mth.sin((float) (progress * 1.5f + Math.PI)) + 1) / 2
			);
		return 0;
	}

	@Override
	public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
		return getColor(stack, layer);
	}

	@Override
	public MapCodec<ChromaticCompoundColor> type() {
		return MAP_CODEC;
	}
}
