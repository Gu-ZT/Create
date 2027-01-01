package com.simibubi.create.api.contraption.storage.item.simple;

import java.util.Optional;
import java.util.function.Function;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.AllTags;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.api.contraption.storage.item.WrapperMountedItemStorage;
import com.simibubi.create.foundation.item.ItemSlots;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Widely-applicable mounted storage implementation.
 * Gets an item handler from the mounted block, copies it to an ItemStacksResourceHandler,
 * and then copies the inventory back to the target when unmounting.
 * All blocks for which this mounted storage is registered must provide a
 * {@link ResourceHandler} to {@link Capabilities.Item#BLOCK}.
 * <br>
 * To use this implementation, either register {@link AllMountedStorageTypes#SIMPLE} to your block
 * manually, or add your block to the {@link AllTags.AllBlockTags#SIMPLE_MOUNTED_STORAGE} tag.
 * It is also possible to extend this class to create your own implementation.
 */
public class SimpleMountedStorage extends WrapperMountedItemStorage<ItemStacksResourceHandler> {
	public static final MapCodec<SimpleMountedStorage> CODEC = codec(SimpleMountedStorage::new);

	public SimpleMountedStorage(MountedItemStorageType<?> type, ResourceHandler<ItemResource> handler) {
		super(type, copyToItemStackHandler(handler));
	}

	public SimpleMountedStorage(ResourceHandler<ItemResource> handler) {
		this(AllMountedStorageTypes.SIMPLE.get(), handler);
	}

	@Override
	public void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be) {
		if (be == null)
			return;

		ResourceHandler<ItemResource> cap = level.getCapability(Capabilities.Item.BLOCK, pos, null);
		if (cap != null) {
			validate(cap).ifPresent(handler -> {
				if (handler instanceof ItemStacksResourceHandler isrh) {
					for (int i = 0; i < handler.size(); i++) {
						isrh.set(i, this.getResource(i), this.getAmountAsInt(i));
					}
					return;
				}
				try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
					for (int i = 0; i < handler.size(); i++) {
						ItemResource existing = handler.getResource(i);
						int existingAmt = handler.getAmountAsInt(i);
						if (!existing.isEmpty() && existingAmt > 0) {
							handler.extract(i, existing, existingAmt, tx);
						}
						ItemResource next = this.getResource(i);
						int nextAmt = this.getAmountAsInt(i);
						if (!next.isEmpty() && nextAmt > 0) {
							handler.insert(i, next, nextAmt, tx);
						}
					}
					tx.commit();
				}
			});
		}
	}

	/**
	 * Make sure the targeted handler is valid for copying items back into.
	 * It is highly recommended to call super in overrides.
	 */
	protected Optional<ResourceHandler<ItemResource>> validate(ResourceHandler<ItemResource> handler) {
		if (handler.size() == this.size()) {
			return Optional.of(handler);
		} else {
			return Optional.empty();
		}
	}

	public static <T extends SimpleMountedStorage> MapCodec<T> codec(Function<ResourceHandler<ItemResource>, T> factory) {
		return ItemSlots.CODEC.xmap(
			slots -> factory.apply(slots.toHandler(ItemStacksResourceHandler::new)),
			storage -> ItemSlots.fromHandler(storage.wrapped)
		).fieldOf("value");
	}
}
