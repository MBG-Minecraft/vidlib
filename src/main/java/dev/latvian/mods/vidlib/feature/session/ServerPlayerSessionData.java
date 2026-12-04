package dev.latvian.mods.vidlib.feature.session;

import dev.latvian.mods.klib.net.S2CPacketConsumer;
import dev.latvian.mods.klib.platform.PlatformModInfo;
import dev.latvian.mods.vidlib.feature.input.PlayerInputChangedEvent;
import dev.latvian.mods.vidlib.feature.input.SyncPlayerInputToClient;
import dev.latvian.mods.vidlib.feature.platform.CommonGameEngine;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.common.NeoForge;

import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

public class ServerPlayerSessionData extends PlayerSessionData {
	public static ServerPlayerSessionData of(ServerPlayer player) {
		return (ServerPlayerSessionData) PlayerSessionData.of(player);
	}

	public final MinecraftServer server;
	public Map<String, PlatformModInfo> clientMods;
	public ServerPlayer player;

	public ServerPlayerSessionData(ServerSessionData worldData, MinecraftServer server, UUID uuid) {
		super(worldData, uuid);
		this.server = server;
		this.clientMods = Map.of();
	}

	public void preTick(ServerPlayer player) {
		CommonGameEngine.INSTANCE.tickPlayer(player, this);
	}

	public void syncPlayer(ServerPlayer player, S2CPacketConsumer packetsToEveryone) {
		if (!prevInput.equals(input)) {
			NeoForge.EVENT_BUS.post(new PlayerInputChangedEvent(player, prevInput, input));
			prevInput = input;
			packetsToEveryone.s2c(new SyncPlayerInputToClient(player.getUUID(), input));
		}
	}

	public Path getDataPath() {
		return server.getWorldPath(LevelResource.DATA).resolve("vidlib/players/" + uuid + ".nbt");
	}

	public void load() {
		dataMap.load(server, getDataPath());
	}

	public void save() {
		dataMap.save(server, this::getDataPath);
	}
}
