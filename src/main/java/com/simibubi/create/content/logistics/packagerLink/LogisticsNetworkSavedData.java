package com.simibubi.create.content.logistics.packagerLink;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.Create;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class LogisticsNetworkSavedData extends SavedData {

	public static final Codec<LogisticsNetworkSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.list(LogisticsNetwork.CODEC)
			.optionalFieldOf("LogisticsNetworks", List.of())
			.forGetter(sd -> new ArrayList<>(Create.LOGISTICS.logisticsNetworks.values()))
	).apply(instance, list -> {
		LogisticsNetworkSavedData sd = new LogisticsNetworkSavedData();
		for (LogisticsNetwork network : list)
			sd.logisticsNetworks.put(network.id, network);
		return sd;
	}));

	public static final SavedDataType<LogisticsNetworkSavedData> TYPE = new SavedDataType<>(
		Create.asResource("logistics"),
		LogisticsNetworkSavedData::new,
		CODEC
	);

	private Map<UUID, LogisticsNetwork> logisticsNetworks = new HashMap<>();

	public Map<UUID, LogisticsNetwork> getLogisticsNetworks() {
		return logisticsNetworks;
	}

	private LogisticsNetworkSavedData() {}

	public static LogisticsNetworkSavedData load(MinecraftServer server) {
		return server.overworld()
			.getDataStorage()
			.computeIfAbsent(TYPE);
	}

}
