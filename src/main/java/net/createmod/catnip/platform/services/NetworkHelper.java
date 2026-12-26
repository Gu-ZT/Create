package net.createmod.catnip.platform.services;

import java.util.Collection;

import org.jspecify.annotations.Nullable;

import dev.anvilcraft.lib.v2.network.util.NetworkUtil;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;

public interface NetworkHelper {
	default void sendToServer(CustomPacketPayload payload) {
		ClientPacketDistributor.sendToServer(payload);
	}

	default void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayer(player, payload);
	}

	default void sendToClients(Collection<ServerPlayer> players, CustomPacketPayload payload) {
		for (ServerPlayer player : players) {
			PacketDistributor.sendToPlayer(player, payload);
		}
	}

	default void sendToAllClients(CustomPacketPayload payload) {
		PacketDistributor.sendToAllPlayers(payload);
	}

	default void sendToAllClientsExcluded(@Nullable ServerPlayer excluded, CustomPacketPayload payload) {
		NetworkUtil.sendToAllPlayersExcluded(excluded, payload);
	}

	default void sendToClientsTrackingEntity(Entity entity, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
	}

	default void sendToClientsTrackingAndSelf(Entity entity, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, payload);
	}

	default void sendToClientsTrackingChunk(ServerLevel level, ChunkPos chunkPos, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersTrackingChunk(level, chunkPos, payload);
	}

	default void sendToClientsAround(ServerLevel level, @Nullable ServerPlayer excluded, Vec3 pos, double radius, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersNear(level, excluded, pos.x, pos.y, pos.z, radius, payload);
	}

	default void sendToClientsAround(ServerLevel level, Vec3 pos, double radius, CustomPacketPayload payload) {
		sendToClientsAround(level, null, pos, radius, payload);
	}

	default void sendToClientsInDimension(ServerLevel level, CustomPacketPayload payload) {
		PacketDistributor.sendToPlayersInDimension(level, payload);
	}
}
