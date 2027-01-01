package com.simibubi.create.content.equipment.clipboard;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.clipboard.ClipboardOverrides.ClipboardType;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public record ClipboardTypeProperty() implements SelectItemModelProperty<ClipboardType> {

	public static final SelectItemModelProperty.Type<ClipboardTypeProperty, ClipboardType> TYPE =
		SelectItemModelProperty.Type.create(MapCodec.unit(new ClipboardTypeProperty()), ClipboardType.CODEC);

	@Override
	public ClipboardType get(
		ItemStack stack,
		@Nullable ClientLevel level,
		@Nullable LivingEntity entity,
		int seed,
		ItemDisplayContext displayContext
	) {
		ClipboardContent content = stack.getOrDefault(AllDataComponents.CLIPBOARD_CONTENT, ClipboardContent.EMPTY);
		return content.type();
	}

	@Override
	public Codec<ClipboardType> valueCodec() {
		return ClipboardType.CODEC;
	}

	@Override
	public Type<? extends SelectItemModelProperty<ClipboardType>, ClipboardType> type() {
		return TYPE;
	}
}
