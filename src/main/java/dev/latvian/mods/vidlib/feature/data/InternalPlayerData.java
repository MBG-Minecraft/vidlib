package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.color.Color;
import dev.latvian.mods.klib.data.DataTypes;
import dev.latvian.mods.klib.util.Empty;
import dev.latvian.mods.klib.util.SkinTexture;
import dev.latvian.mods.vidlib.feature.auto.AutoInit;
import dev.latvian.mods.vidlib.feature.clothing.PlayerClothing;
import dev.latvian.mods.vidlib.feature.plumbob.Plumbob;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public interface InternalPlayerData {
	DataKey<PlayerSessionData, Boolean> ONLINE = DataKey.PLAYER.createEphemeralBoolean("online", false);
	DataKey<PlayerSessionData, Boolean> STAFF = DataKey.PLAYER.createEphemeralBoolean("staff", false);
	DataKey<PlayerSessionData, Boolean> TALENT = DataKey.PLAYER.createEphemeralBoolean("talent", false);
	DataKey<PlayerSessionData, Boolean> AFK = DataKey.PLAYER.createEphemeralBoolean("afk", false);
	DataKey<PlayerSessionData, String> NAME = DataKey.PLAYER.createString("name", "");
	DataKey<PlayerSessionData, Boolean> CAN_FLY = DataKey.PLAYER.createBoolean("can_fly", false);
	DataKey<PlayerSessionData, Boolean> SUSPENDED = DataKey.PLAYER.createBoolean("suspended", false);
	DataKey<PlayerSessionData, @Nullable Component> NICKNAME = DataKey.PLAYER.builder("nickname", DataTypes.TEXT_COMPONENT, null).preProcess(component -> Empty.isEmpty(component) ? null : component).build();
	DataKey<PlayerSessionData, @Nullable Plumbob> PLUMBOB = DataKey.PLAYER.create("plumbob", Plumbob.DATA_TYPE, null);
	DataKey<PlayerSessionData, PlayerClothing> CLOTHING = DataKey.PLAYER.create("clothing", PlayerClothing.DATA_TYPE, () -> PlayerClothing.NONE);
	DataKey<PlayerSessionData, @Nullable SkinTexture> SKIN_OVERRIDE = DataKey.PLAYER.create("skin_override", SkinTexture.DATA_TYPE, null);
	DataKey<PlayerSessionData, ClientAsset.@Nullable Texture> CAPE_OVERRIDE = DataKey.PLAYER.create("cape_override", DataTypes.TEXTURE, null);
	DataKey<PlayerSessionData, ClientAsset.@Nullable Texture> ELYTRA_OVERRIDE = DataKey.PLAYER.create("elytra_override", DataTypes.TEXTURE, null);
	DataKey<PlayerSessionData, Float> FLIGHT_SPEED_MOD = DataKey.PLAYER.createFloat("flight_speed_mod", 1F); // 0F, 20F
	DataKey<PlayerSessionData, @Nullable Color> GLOW_COLOR = DataKey.PLAYER.create("glow_color", Color.DATA_TYPE, null);
	DataKey<PlayerSessionData, Boolean> TRANSLUCENT = DataKey.PLAYER.createBoolean("translucent", false);
	DataKey<PlayerSessionData, Float> BRIGHTNESS_OVERRIDE = DataKey.PLAYER.createFloat("brightness_override", 0F); // 0F, 1F
	DataKey<PlayerSessionData, Boolean> HARDCORE_HEARTS = DataKey.PLAYER.createBoolean("hardcore_hearts", false);

	@AutoInit
	static void bootstrap() {
	}
}
