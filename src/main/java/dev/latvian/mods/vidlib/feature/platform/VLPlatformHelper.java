package dev.latvian.mods.vidlib.feature.platform;

import com.google.gson.JsonObject;
import dev.latvian.mods.klib.KLib;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.RefType;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.feature.auto.AutoInit;
import dev.latvian.mods.vidlib.feature.camera.ScreenShakeType;
import dev.latvian.mods.vidlib.feature.capture.PacketCapture;
import dev.latvian.mods.vidlib.feature.cutscene.step.CutsceneStepType;
import dev.latvian.mods.vidlib.feature.font.TTFFile;
import dev.latvian.mods.vidlib.feature.progressqueue.ProgressQueue;
import dev.latvian.mods.vidlib.feature.screeneffect.ScreenEffect;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import dev.latvian.mods.vidlib.feature.zone.ResolvedZone;
import dev.latvian.mods.vidlib.feature.zone.Zone;
import dev.latvian.mods.vidlib.feature.zone.ZoneHit;
import dev.mrbeastgaming.mods.hub.api.gateway.HubGatewayEventRegistry;
import dev.mrbeastgaming.mods.hub.api.gateway.HubServerGateway;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

import java.nio.file.Path;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class VLPlatformHelper {
	public static VLPlatformHelper INSTANCE = new VLPlatformHelper();

	public PlatformType getPlatform() {
		return PlatformType.OTHER;
	}

	public void finishPacketCapture(PacketCapture packetCapture) {
	}

	public void packetCaptureMetadata(PacketCapture packetCapture, JsonObject metadata) {
	}

	public void collectDynamicResources(PackType type, Consumer<Identifier> callback) {
	}

	public void collectScreenShakeTypes(CustomRegistryTypeCollector<ScreenShakeType> registry) {
		ScreenShakeType.builtInTypes(registry);
	}

	public void collectScreenEffectTypes(CustomRegistryTypeCollector<ScreenEffect> registry) {
		ScreenEffect.builtInTypes(registry);
	}

	public void collectCutsceneStepTypes(CustomRegistryTypeCollector<CutsceneStepType> registry) {
		CutsceneStepType.builtInTypes(registry);
	}

	public void collectTTFFiles(CustomRegistryTypeCollector<TTFFile> registry) {
		TTFFile.builtInTypes(registry);
	}

	public Path getPlayerDataDirectory(MinecraftServer server) {
		return server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve("vidlib");
	}

	public void collectServerGatewayEventHandlers(HubGatewayEventRegistry<MinecraftServer> registry) {
		HubServerGateway.registerBuiltIn(registry);
	}

	public void pauseSaving(MinecraftServer server) {
		for (var level : server.getAllLevels()) {
			if (level != null) {
				level.noSave = true;
			}
		}

		server.saveEverything(true, true, true);
	}

	public void resumeSaving(MinecraftServer server) {
		for (var level : server.getAllLevels()) {
			if (level != null) {
				level.noSave = false;
			}
		}
	}

	public void onServerReady(MinecraftServer server) {
		CommonGameEngine.INSTANCE.setupServer(server);
		AutoInit.Type.SERVER_STARTED.invoke(server);
	}

	public void scheduleServerReady(MinecraftServer server) {
		onServerReady(server);
	}

	public void displayProgressQueue(ProgressQueue queue) {
	}

	public String getVersionString() {
		return "KLib:" + KLib.VERSION + "\nVidLib:" + VidLib.VERSION;
	}

	public void generateZones(BiConsumer<String, Zone> zone, RefType refType) {
	}

	public void entityEnteredZone(ResolvedZone zone, Level level, Entity entity) {
	}

	public void entityExitedZone(ResolvedZone zone, Level level, Entity entity) {
	}

	public void playerClickedOnZone(Player player, ZoneHit hit) {
	}

	public LevelSessionData<?> getClientSessionData(Level level) {
		throw new IllegalStateException("Wrong side");
	}

	public void refreshNames(Player player) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.level().getServer().getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, serverPlayer));
		}
	}
}
