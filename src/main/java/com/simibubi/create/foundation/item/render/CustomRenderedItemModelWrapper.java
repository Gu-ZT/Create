package com.simibubi.create.foundation.item.render;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.mixin.accessor.ItemStackRenderStateAccessor;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Wraps an existing MC 26.4.1 {@link ItemModel} so Create's {@link CustomRenderedItemModelRenderer}
 * executes inside {@link ItemStackRenderState.LayerRenderState#setupSpecialModel} while preserving
 * the base JSON model's display transforms, lighting flags, particle icon, and enchantment glint.
 */
public class CustomRenderedItemModelWrapper implements ItemModel {

	private final ItemModel delegate;
	private final CustomRenderedItemModelRenderer customRenderer;
	@Nullable
	private final PartialModel basePartial;
	private final boolean keepDelegateInGui;
	private final SpecialModelRenderer<RenderArg> specialAdapter;

	public CustomRenderedItemModelWrapper(
		ItemModel delegate,
		CustomRenderedItemModelRenderer customRenderer,
		@Nullable PartialModel basePartial,
		boolean keepDelegateInGui
	) {
		this.delegate = delegate;
		this.customRenderer = customRenderer;
		this.basePartial = basePartial;
		this.keepDelegateInGui = keepDelegateInGui;
		this.specialAdapter = new SpecialModelRenderer<>() {
			@Override
			public void submit(
				@Nullable RenderArg arg,
				PoseStack ms,
				SubmitNodeCollector collector,
				int light,
				int overlay,
				boolean hasFoil,
				int outlineColor
			) {
				if (arg == null)
					return;
				BlockStateModel baked = basePartial != null ? basePartial.get() : null;
				CustomRenderedItemModel model = baked != null ? new CustomRenderedItemModel(baked) : null;
				customRenderer.renderByItem(arg.stack(), model, arg.displayContext(), ms, collector, light, overlay);
			}

			@Override
			public void getExtents(Consumer<Vector3fc> output) {
			}

			@Override
			public RenderArg extractArgument(ItemStack stack) {
				return new RenderArg(stack, ItemDisplayContext.NONE);
			}
		};
	}

	@Override
	public void update(
		ItemStackRenderState state,
		ItemStack stack,
		ItemModelResolver resolver,
		ItemDisplayContext displayContext,
		@Nullable ClientLevel level,
		@Nullable ItemOwner owner,
		int seed
	) {
		delegate.update(state, stack, resolver, displayContext, level, owner, seed);
		if (keepDelegateInGui && displayContext == ItemDisplayContext.GUI)
			return;

		state.setAnimated();
		ItemStackRenderStateAccessor accessor = (ItemStackRenderStateAccessor) state;
		int count = accessor.create$getActiveLayerCount();
		ItemStackRenderState.LayerRenderState layer =
			count > 0 ? accessor.create$getLayers()[count - 1] : state.newLayer();
		layer.setupSpecialModel(specialAdapter, new RenderArg(stack, displayContext));
	}

	private record RenderArg(ItemStack stack, ItemDisplayContext displayContext) {
	}
}
