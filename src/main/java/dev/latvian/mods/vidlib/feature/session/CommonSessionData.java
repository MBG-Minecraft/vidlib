package dev.latvian.mods.vidlib.feature.session;

import com.google.gson.JsonElement;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import dev.latvian.mods.klib.KLibBuiltInRegistries;
import dev.latvian.mods.klib.knumber.KNumberVariables;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.S2CPacketConsumer;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.Ref;
import dev.latvian.mods.klib.util.GameUtils;
import dev.latvian.mods.klib.util.LevelGameTimeProvider;
import dev.latvian.mods.klib.util.PauseType;
import dev.latvian.mods.klib.util.Side;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.core.api.client.VLClientPacketListener;
import dev.latvian.mods.vidlib.feature.data.DataKey;
import dev.latvian.mods.vidlib.feature.data.DataMap;
import dev.latvian.mods.vidlib.feature.data.InitLevelDataPayload;
import dev.latvian.mods.vidlib.feature.data.InitPlayerDataPayload;
import dev.latvian.mods.vidlib.feature.data.InitServerDataPayload;
import dev.latvian.mods.vidlib.feature.data.InternalServerData;
import dev.latvian.mods.vidlib.feature.input.SyncPlayerInputToClient;
import dev.latvian.mods.vidlib.feature.prop.builtin.tv.TVData;
import dev.latvian.mods.vidlib.feature.zone.LevelZones;
import dev.latvian.mods.vidlib.feature.zone.ResolvedZone;
import dev.latvian.mods.vidlib.feature.zone.Zone;
import dev.latvian.mods.vidlib.util.NameDrawType;
import dev.latvian.mods.vidlib.util.RepeatingTask;
import dev.latvian.mods.vidlib.util.ScheduledTask;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public abstract class CommonSessionData implements LevelGameTimeProvider {
	public static CommonSessionData of(Level level) {
		return LevelSessionData.of(level).commonData;
	}

	public static CommonSessionData of(Player player) {
		return PlayerSessionData.of(player).commonData;
	}

	public static CommonSessionData of(Context ctx) {
		return switch (ctx.listener()) {
			case VLClientPacketListener listener -> listener.vl$getCommonData();
			case ServerCommonPacketListenerImpl lc -> ServerSessionData.of(GameUtils.getServer(lc));
			case null, default -> throw new IllegalStateException("Unknown listener type: " + ctx.listener());
		};
	}

	public final Side side;
	public final Map<ResourceKey<Level>, LevelSessionData<?>> levelMap;
	public final Map<UUID, PlayerSessionData> playerMap;
	public final KNumberVariables globalVariables;
	public final ScheduledTask.Handler scheduledTaskHandler;
	public final DataMap<CommonSessionData> dataMap;
	public RegistryAccess registryAccess;
	public DynamicOps<JsonElement> jsonOps;
	public DynamicOps<Tag> nbtOps;
	public TagParser<Tag> nbtParser;
	public boolean isReplay;
	public final Map<String, ParticleOptions> particleCache;
	public PlatformType serverPlatformType;

	public CommonSessionData(Side side, RegistryAccess registryAccess) {
		this.side = side;
		this.levelMap = new Reference2ObjectOpenHashMap<>();
		this.playerMap = new Object2ObjectOpenHashMap<>();
		this.globalVariables = new KNumberVariables();
		this.scheduledTaskHandler = new ScheduledTask.Handler(this);
		this.dataMap = new DataMap<>(this, this, DataKey.SERVER);
		updateOps(registryAccess);
		this.isReplay = false;
		this.particleCache = new Object2ObjectOpenHashMap<>();
		this.serverPlatformType = PlatformType.OTHER;
	}

	public abstract ResourceManager getResourceManager();

	public abstract PauseType getPauseType();

	public LevelSessionData<?> getLevel(ResourceKey<Level> dimension) {
		var data = levelMap.get(dimension);

		if (data == null) {
			data = createLevelData(dimension);
			levelMap.put(dimension, data);
		}

		return data;
	}

	protected abstract LevelSessionData<?> createLevelData(ResourceKey<Level> dimension);

	public PlayerSessionData getPlayer(UUID uuid) {
		return playerMap.computeIfAbsent(uuid, this::createPlayerData);
	}

	protected abstract PlayerSessionData createPlayerData(UUID uuid);

	public void updateOps(@Nullable RegistryAccess r) {
		registryAccess = r == null ? KLibBuiltInRegistries.getRegistryAccess() : r;
		jsonOps = registryAccess.createSerializationContext(JsonOps.INSTANCE);
		nbtOps = registryAccess.createSerializationContext(NbtOps.INSTANCE);
		nbtParser = TagParser.create(nbtOps);
	}

	public void preTick(PauseType pauseType) {
	}

	public void postTick(PauseType pauseType) {
		if (pauseType.tick()) {
			scheduledTaskHandler.tick();
		}
	}

	public void schedule(int delay, Runnable task) {
		scheduledTaskHandler.run(delay, new RepeatingTask.WrappedRunnable(task));
	}

	public void scheduleRepeating(int delay, RepeatingTask task) {
		scheduledTaskHandler.run(delay, task);
	}

	public void removePlayer(UUID uuid) {
		playerMap.remove(uuid);
	}

	public ParticleOptions getParticleOptions(String string) {
		return particleCache.computeIfAbsent(string, str -> {
			try {
				return ParticleArgument.readParticle(new StringReader(string), registryAccess);
			} catch (Exception ex) {
				VidLib.LOGGER.error("Failed to parse particle from '" + str + "'", ex);
				return DustParticleOptions.REDSTONE;
			}
		});
	}

	public void updateZones(Collection<Ref<Zone>> values) {
		for (var level : levelMap.values()) {
			level.zones.update(List.of());
		}

		var map = new Reference2ObjectOpenHashMap<LevelZones, List<ResolvedZone>>();

		for (var zone : values) {
			var zones = getLevel(zone.value().dimension()).zones;
			map.computeIfAbsent(zones, _ -> new ArrayList<>()).add(new ResolvedZone(zones, zone));
		}

		for (var entry : map.entrySet()) {
			entry.getKey().update(entry.getValue());
		}
	}

	public boolean getHidePlumbobs() {
		return dataMap.get(InternalServerData.HIDE_PLUMBOBS);
	}

	public void setHidePlumbobs(boolean value) {
		dataMap.set(InternalServerData.HIDE_PLUMBOBS, value);
	}

	public NameDrawType getNameDrawType() {
		return dataMap.get(InternalServerData.NAME_DRAW_TYPE);
	}

	public void setNameDrawType(NameDrawType value) {
		dataMap.set(InternalServerData.NAME_DRAW_TYPE, value);
	}

	public void setNameDrawDistance(double min, double mid, double max) {
		dataMap.set(InternalServerData.NAME_DRAW_MIN_DIST, min);
		dataMap.set(InternalServerData.NAME_DRAW_MID_DIST, mid);
		dataMap.set(InternalServerData.NAME_DRAW_MAX_DIST, max);
	}

	public TVData getTV() {
		return dataMap.get(InternalServerData.TV);
	}

	public void setTV(TVData value) {
		dataMap.set(InternalServerData.TV, value);
	}

	public void syncData(RegistryAccess registryAccess, PlatformType platformType, S2CPacketConsumer packets, @Nullable PlayerSessionData self) {
		dataMap.s2cInit(registryAccess, platformType, packets, InitServerDataPayload::new);

		for (var levelData : levelMap.values()) {
			levelData.dataMap.s2cInit(registryAccess, platformType, packets, InitLevelDataPayload::new);
		}

		if (self != null) {
			self.dataMap.s2cInit(registryAccess, platformType, packets, InitPlayerDataPayload::new);
		}

		for (var s : playerMap.values()) {
			if (s != self) {
				packets.s2c(new SyncPlayerInputToClient(s.uuid, s.input));
				s.dataMap.s2cInit(registryAccess, platformType, packets, InitPlayerDataPayload::new);
			}
		}
	}
}
