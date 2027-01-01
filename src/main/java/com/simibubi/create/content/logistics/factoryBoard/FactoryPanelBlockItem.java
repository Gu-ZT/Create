package com.simibubi.create.content.logistics.factoryBoard;

import java.util.UUID;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class FactoryPanelBlockItem extends LogisticallyLinkedBlockItem {

	public FactoryPanelBlockItem(Block pBlock, Properties pProperties) {
		super(pBlock, pProperties);
	}

	@Override
	public InteractionResult place(BlockPlaceContext pContext) {
		ItemStack stack = pContext.getItemInHand();

		if (!isTuned(stack)) {
			AllSoundEvents.DENY.playOnServer(pContext.getLevel(), pContext.getClickedPos());
			if (pContext.getPlayer() != null)
				pContext.getPlayer()
					.sendOverlayMessage(CreateLang.translate("factory_panel.tune_before_placing")
						.component());
			return InteractionResult.FAIL;
		}

		return super.place(pContext);
	}

	@Override
	protected boolean placeBlock(BlockPlaceContext ctx, BlockState state) {
		if (!super.placeBlock(ctx, state))
			return false;
		fixCtrlCopiedStack(ctx.getItemInHand());
		return true;
	}

	public static ItemStack fixCtrlCopiedStack(ItemStack stack) {
		// Salvage frequency data from one of the panel slots
		if (isTuned(stack) && networkFromStack(stack) == null) {
			TypedEntityData<BlockEntityType<?>> existing = stack.get(DataComponents.BLOCK_ENTITY_DATA);
			CompoundTag bet = existing != null ? existing.copyTagWithoutId() : new CompoundTag();
			CompoundTag source = bet.contains(SyncedBlockEntity.CREATE_DATA_KEY)
				? bet.getCompoundOrEmpty(SyncedBlockEntity.CREATE_DATA_KEY)
				: bet;
			UUID frequency = UUID.randomUUID();

			for (PanelSlot slot : PanelSlot.values()) {
				CompoundTag panelTag = source.getCompoundOrEmpty(CreateLang.asId(slot.name()));
				frequency = panelTag.read("Freq", UUIDUtil.CODEC).orElse(frequency);
			}

			CompoundTag createData = new CompoundTag();
			createData.store("Freq", UUIDUtil.CODEC, frequency);
			bet = new CompoundTag();
			bet.put(SyncedBlockEntity.CREATE_DATA_KEY, createData);

			BlockEntityType<?> beType = ((IBE<?>) ((BlockItem) stack.getItem()).getBlock()).getBlockEntityType();
			stack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(beType, bet));
		}

		return stack;
	}

}
