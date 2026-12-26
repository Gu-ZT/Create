package com.simibubi.create.foundation.blockEntity;

import org.jetbrains.annotations.NotNull;

import com.simibubi.create.foundation.utility.GlobalRegistryAccess;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class SyncedBlockEntity extends BlockEntity {
	public static final String CREATE_DATA_KEY = "CreateData";

	public SyncedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected HolderLookup.Provider resolveRegistries(HolderGetter.Provider provider) {
		if (provider instanceof HolderLookup.Provider lookup)
			return lookup;
		if (level != null)
			return level.registryAccess();
		HolderLookup.Provider global = GlobalRegistryAccess.get();
		return global != null ? global : HolderLookup.Provider.create(java.util.stream.Stream.empty());
	}

	@Override
	protected final void loadAdditional(@NotNull ValueInput input) {
		super.loadAdditional(input);
		CompoundTag tag = input.read(CREATE_DATA_KEY, CompoundTag.CODEC).orElseGet(CompoundTag::new);
		loadAdditional(tag, resolveRegistries(input.lookup()));
	}

	@Override
	protected final void saveAdditional(@NotNull ValueOutput output) {
		super.saveAdditional(output);
		CompoundTag tag = new CompoundTag();
		HolderLookup.Provider registries = level != null
			? level.registryAccess()
			: resolveRegistries(null);
		saveAdditional(tag, registries);
		if (!tag.isEmpty()) {
			output.store(CREATE_DATA_KEY, CompoundTag.CODEC, tag);
		}
	}

	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
	}

	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
	}

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		CompoundTag data = writeClient(new CompoundTag(), resolveRegistries(registries));
		CompoundTag wrapper = new CompoundTag();
		if (!data.isEmpty()) {
			wrapper.put(CREATE_DATA_KEY, data);
		}
		return wrapper;
	}

	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public void handleUpdateTag(ValueInput input) {
		CompoundTag tag = input.read(CREATE_DATA_KEY, CompoundTag.CODEC).orElseGet(CompoundTag::new);
		readClient(tag, resolveRegistries(input.lookup()));
	}

	@Override
	public void onDataPacket(Connection net, ValueInput input) {
		CompoundTag tag = input.read(CREATE_DATA_KEY, CompoundTag.CODEC).orElseGet(CompoundTag::new);
		readClient(tag, resolveRegistries(input.lookup()));
	}

	// Special handling for client update packets
	public void readClient(CompoundTag tag, HolderLookup.Provider registries) {
		loadAdditional(tag, registries);
	}

	// Special handling for client update packets
	public CompoundTag writeClient(CompoundTag tag, HolderLookup.Provider registries) {
		saveAdditional(tag, registries);
		return tag;
	}

	public void sendData() {
		if (level instanceof ServerLevel serverLevel)
			serverLevel.getChunkSource().blockChanged(getBlockPos());
	}

	public void notifyUpdate() {
		setChanged();
		sendData();
	}

	public HolderGetter<Block> blockHolderGetter() {
		return level != null ? level.holderLookup(Registries.BLOCK) : BuiltInRegistries.BLOCK;
	}
}
