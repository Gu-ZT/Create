package com.simibubi.create.content.logistics.packagerLink;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.Create;

import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public class LogisticsNetwork {

	public static final Codec<LogisticsNetwork> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		UUIDUtil.CODEC.fieldOf("Id").forGetter(n -> n.id),
		Codec.list(RequestPromise.CODEC).optionalFieldOf("Promises", List.of()).forGetter(n -> n.panelPromises.flatten(false)),
		Codec.list(GlobalPos.CODEC).optionalFieldOf("Links", List.of()).forGetter(n -> new ArrayList<>(n.totalLinks)),
		UUIDUtil.CODEC.optionalFieldOf("Owner").forGetter(n -> Optional.ofNullable(n.owner)),
		Codec.BOOL.optionalFieldOf("Locked", false).forGetter(n -> n.locked)
	).apply(instance, (id, promises, links, owner, locked) -> {
		LogisticsNetwork network = new LogisticsNetwork(id);
		for (RequestPromise promise : promises)
			network.panelPromises.add(promise);
		network.totalLinks.addAll(links);
		network.owner = owner.orElse(null);
		network.locked = locked;
		return network;
	}));

	public UUID id;
	public RequestPromiseQueue panelPromises;

	public Set<GlobalPos> totalLinks;
	public Set<GlobalPos> loadedLinks;

	public UUID owner;
	public boolean locked;

	public LogisticsNetwork(UUID networkId) {
		id = networkId;
		panelPromises = new RequestPromiseQueue(Create.LOGISTICS::markDirty);
		totalLinks = new HashSet<>();
		loadedLinks = new HashSet<>();
		owner = null;
		locked = false;
	}

	public CompoundTag write(HolderLookup.Provider registries) {
		CompoundTag tag = new CompoundTag();
		tag.store("Id", UUIDUtil.CODEC, id);
		tag.put("Promises", panelPromises.write(registries));

		tag.put("Links", NBTHelper.writeCompoundList(totalLinks, p -> {
			CompoundTag nbt = new CompoundTag();
			NBTHelper.writeBlockPos(nbt, "Pos", p.pos());
			if (p.dimension() != Level.OVERWORLD)
				NBTHelper.writeResourceLocation(nbt, "Dim", p.dimension().identifier());
			return nbt;
		}));

		if (owner != null)
			tag.store("Owner", UUIDUtil.CODEC, owner);

		tag.putBoolean("Locked", locked);
		return tag;
	}

	public static LogisticsNetwork read(CompoundTag tag, HolderLookup.Provider registries) {
		LogisticsNetwork network = new LogisticsNetwork(tag.read("Id", UUIDUtil.CODEC).orElseGet(UUID::randomUUID));
		network.panelPromises = RequestPromiseQueue.read(tag.getCompoundOrEmpty("Promises"), registries, Create.LOGISTICS::markDirty);

		NBTHelper.iterateCompoundList(tag.getListOrEmpty("Links"), nbt -> {
			network.totalLinks.add(GlobalPos.of(nbt.contains("Dim")
				? ResourceKey.create(Registries.DIMENSION, NBTHelper.readResourceLocation(nbt, "Dim"))
				: Level.OVERWORLD, NBTHelper.readBlockPos(nbt, "Pos")));
		});

		network.owner = tag.read("Owner", UUIDUtil.CODEC).orElse(null);
		network.locked = tag.getBooleanOr("Locked", false);

		return network;
	}

}
