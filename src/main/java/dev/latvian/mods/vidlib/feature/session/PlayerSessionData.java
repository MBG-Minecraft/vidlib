package dev.latvian.mods.vidlib.feature.session;

import dev.latvian.mods.klib.color.Color;
import dev.latvian.mods.klib.entity.PlayerInput;
import dev.latvian.mods.klib.net.S2CPacketConsumer;
import dev.latvian.mods.klib.registry.CustomRegistry;
import dev.latvian.mods.klib.util.Empty;
import dev.latvian.mods.klib.util.SkinTexture;
import dev.latvian.mods.vidlib.core.VLExtensions;
import dev.latvian.mods.vidlib.feature.clothing.PlayerClothing;
import dev.latvian.mods.vidlib.feature.data.DataKey;
import dev.latvian.mods.vidlib.feature.data.DataMap;
import dev.latvian.mods.vidlib.feature.data.InternalPlayerData;
import dev.latvian.mods.vidlib.feature.data.SyncPlayerDataPayload;
import dev.latvian.mods.vidlib.feature.entity.PlayerProfiles;
import dev.latvian.mods.vidlib.feature.input.SyncPlayerInputToClient;
import dev.latvian.mods.vidlib.feature.plumbob.Plumbob;
import dev.latvian.mods.vidlib.feature.prop.PropRemoveType;
import dev.latvian.mods.vidlib.feature.prop.RemoveAllPropsPayload;
import dev.latvian.mods.vidlib.feature.zone.ResolvedZone;
import dev.latvian.mods.vidlib.feature.zone.ZoneTag;
import dev.latvian.mods.vidlib.math.knumber.SyncGlobalNumberVariablesPayload;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

public class PlayerSessionData implements Comparable<PlayerSessionData> {
	private static final Function<Player, PlayerSessionData> FACTORY = player -> LevelSessionData.of(player.level()).commonData.getPlayer(player.getUUID());

	public static PlayerSessionData of(Player player) {
		return VLExtensions.compute(player, 522, FACTORY);
	}

	public final CommonSessionData commonData;
	public final UUID uuid;
	public final DataMap<PlayerSessionData> dataMap;
	public final long startTime;
	public PlayerInput prevInput;
	public PlayerInput input;
	public List<ResolvedZone> zonesIn;
	public Set<ZoneTag> zoneTagsIn;

	public PlayerSessionData(CommonSessionData commonData, UUID uuid) {
		this.commonData = commonData;
		this.uuid = uuid;
		this.dataMap = new DataMap<>(commonData, this, DataKey.PLAYER);
		this.startTime = System.currentTimeMillis();
		this.prevInput = PlayerInput.NONE;
		this.input = PlayerInput.NONE;
		this.zonesIn = List.of();
		this.zoneTagsIn = Set.of();
	}

	@Override
	public String toString() {
		return getClass().getSimpleName() + "[" + uuid + "]";
	}

	/**
	 * syncType 0 = reload
	 * syncType 1 = replay snapshot
	 * syncType 2 = login
	 */
	public void sync(S2CPacketConsumer packets, Player player, int syncType) {
		var level = player.level();

		if (level.getServer() != null) {
			packets.s2c(level.getServer().clockManager().createFullSyncPacket());
		}
		// packets.s2c(new ServerFeaturesPayload(FeatureSet.SERVER_FEATURES.get()));

		CustomRegistry.syncAll(player, packets);

		packets.s2c(new SyncGlobalNumberVariablesPayload(commonData.globalVariables));

		if (syncType > 0) {
			player.refreshDisplayName();

			if (player instanceof ServerPlayer serverPlayer) {
				serverPlayer.refreshTabListName();
			}
		}

		commonData.sync(packets);

		dataMap.syncAll(packets, SyncPlayerDataPayload::new);

		for (var s : commonData.playerMap.values()) {
			if (s != this) {
				packets.s2c(new SyncPlayerInputToClient(s.uuid, s.input));
				s.dataMap.syncAll(packets, SyncPlayerDataPayload::new);
			}
		}

		if (syncType > 0) {
			var props = LevelSessionData.of(level).props;

			if (syncType == 1) {
				packets.s2c(new RemoveAllPropsPayload(PropRemoveType.REPLAY));
			}

			for (var prop : props.levelProps) {
				packets.s2c(prop.createAddPacket());
			}
		}
	}

	public boolean isOnline() {
		return dataMap.get(InternalPlayerData.ONLINE);
	}

	public void setOnline(boolean value) {
		dataMap.set(InternalPlayerData.ONLINE, value);
	}

	public boolean isStaff() {
		return dataMap.get(InternalPlayerData.STAFF);
	}

	public void setStaff(boolean value) {
		dataMap.set(InternalPlayerData.STAFF, value);
	}

	public boolean isTalent() {
		return dataMap.get(InternalPlayerData.TALENT);
	}

	public void setTalent(boolean value) {
		dataMap.set(InternalPlayerData.TALENT, value);
	}

	public final boolean isStaffOrTalent() {
		return isStaff() || isTalent();
	}

	public boolean isAFK() {
		return dataMap.get(InternalPlayerData.AFK);
	}

	public void setAFK(boolean value) {
		dataMap.set(InternalPlayerData.AFK, value);
	}

	public boolean getCanFly() {
		return dataMap.get(InternalPlayerData.CAN_FLY);
	}

	public void setCanFly(boolean value) {
		dataMap.set(InternalPlayerData.CAN_FLY, value);
	}

	public String getName() {
		var name = dataMap.get(InternalPlayerData.NAME);

		if (name.isEmpty()) {
			name = PlayerProfiles.getName(uuid);
			dataMap.set(InternalPlayerData.NAME, name);
		}

		return name;
	}

	public void setName(String name) {
		dataMap.set(InternalPlayerData.NAME, name);
	}

	public boolean isSuspended() {
		return dataMap.get(InternalPlayerData.SUSPENDED);
	}

	public void setSuspended(boolean value) {
		dataMap.set(InternalPlayerData.SUSPENDED, value);
	}

	public Component getNickname() {
		return dataMap.get(InternalPlayerData.NICKNAME);
	}

	public void setNickname(Component nickname) {
		dataMap.set(InternalPlayerData.NICKNAME, Empty.isEmpty(nickname) ? Empty.COMPONENT : nickname);
	}

	@Nullable
	public Plumbob getPlumbob() {
		return dataMap.get(InternalPlayerData.PLUMBOB);
	}

	public void setPlumbob(@Nullable Plumbob icon) {
		dataMap.set(InternalPlayerData.PLUMBOB, icon);
	}

	public PlayerClothing getClothing() {
		return dataMap.get(InternalPlayerData.CLOTHING);
	}

	public void setClothing(PlayerClothing clothing) {
		dataMap.set(InternalPlayerData.CLOTHING, clothing);
	}

	@Nullable
	public SkinTexture getSkinOverride() {
		return dataMap.get(InternalPlayerData.SKIN_OVERRIDE);
	}

	public void setSkinOverride(@Nullable SkinTexture skin) {
		dataMap.set(InternalPlayerData.SKIN_OVERRIDE, skin);
	}

	public ClientAsset.@Nullable Texture getCapeOverride() {
		return dataMap.get(InternalPlayerData.CAPE_OVERRIDE);
	}

	public void setCapeOverride(ClientAsset.@Nullable Texture cape) {
		dataMap.set(InternalPlayerData.CAPE_OVERRIDE, cape);
	}

	public ClientAsset.@Nullable Texture getElytraOverride() {
		return dataMap.get(InternalPlayerData.ELYTRA_OVERRIDE);
	}

	public void setElytraOverride(ClientAsset.@Nullable Texture cape) {
		dataMap.set(InternalPlayerData.ELYTRA_OVERRIDE, cape);
	}

	public float getFlightSpeedMod() {
		return dataMap.get(InternalPlayerData.FLIGHT_SPEED_MOD);
	}

	public void setFlightSpeedMod(float value) {
		dataMap.set(InternalPlayerData.FLIGHT_SPEED_MOD, value);
	}

	@Nullable
	public Color getGlowColor() {
		return dataMap.get(InternalPlayerData.GLOW_COLOR);
	}

	public void setGlowColor(@Nullable Color value) {
		dataMap.set(InternalPlayerData.GLOW_COLOR, value);
	}

	public boolean isTranslucent() {
		return dataMap.get(InternalPlayerData.TRANSLUCENT);
	}

	public void setTranslucent(boolean value) {
		dataMap.set(InternalPlayerData.TRANSLUCENT, value);
	}

	public float getBrightnessOverride() {
		return dataMap.get(InternalPlayerData.BRIGHTNESS_OVERRIDE);
	}

	public void setBrightnessOverride(float value) {
		dataMap.set(InternalPlayerData.BRIGHTNESS_OVERRIDE, value);
	}

	public boolean getHardcoreHearts() {
		return dataMap.get(InternalPlayerData.HARDCORE_HEARTS);
	}

	public void setHardcoreHearts(boolean value) {
		dataMap.set(InternalPlayerData.HARDCORE_HEARTS, value);
	}

	@Override
	public int compareTo(@NonNull PlayerSessionData o) {
		return getName().compareToIgnoreCase(o.getName());
	}

	public void closed() {
	}
}
