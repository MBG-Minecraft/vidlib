package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.vidlib.feature.auto.AutoInit;
import dev.latvian.mods.vidlib.feature.maptextureoverride.MapTextureOverrides;
import dev.latvian.mods.vidlib.feature.prop.builtin.tv.TVData;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import dev.latvian.mods.vidlib.util.NameDrawType;

public interface InternalServerData {
	DataKey<CommonSessionData, PlatformType> PLATFORM = DataKey.SERVER.createEnum("platform", PlatformType.DATA_TYPE, PlatformHelper.INSTANCE.getPlatform());
	DataKey<CommonSessionData, Boolean> HIDE_PLUMBOBS = DataKey.SERVER.createBoolean("hide_plumbobs", false);
	DataKey<CommonSessionData, NameDrawType> NAME_DRAW_TYPE = DataKey.SERVER.createEnum("name_draw_type", NameDrawType.DATA_TYPE, NameDrawType.VANILLA);
	DataKey<CommonSessionData, Double> NAME_DRAW_MIN_DIST = DataKey.SERVER.createDouble("name_draw_min_dist", 20D);
	DataKey<CommonSessionData, Double> NAME_DRAW_MID_DIST = DataKey.SERVER.createDouble("name_draw_mid_dist", 170D);
	DataKey<CommonSessionData, Double> NAME_DRAW_MAX_DIST = DataKey.SERVER.createDouble("name_draw_max_dist", 230D);
	DataKey<CommonSessionData, Float> NAME_DRAW_MIN_SIZE = DataKey.SERVER.createFloat("name_draw_min_size", 0.5F);
	DataKey<CommonSessionData, Boolean> NAME_MUST_SEE = DataKey.SERVER.createBoolean("name_must_see", false);
	DataKey<CommonSessionData, Long> GLOBAL_STOPWATCH = DataKey.SERVER.createVarLong("global_stopwatch", 0L);
	DataKey<CommonSessionData, Long> GLOBAL_STOPWATCH_START = DataKey.SERVER.createVarLong("global_stopwatch_start", 0L);
	DataKey<CommonSessionData, MapTextureOverrides> MAP_TEXTURE_OVERRIDES = DataKey.SERVER.create("map_texture_overrides", MapTextureOverrides.DATA_TYPE, () -> MapTextureOverrides.EMPTY);
	DataKey<CommonSessionData, Integer> MIN_FAKE_LAG = DataKey.SERVER.createVarInt("min_fake_lag", 0);
	DataKey<CommonSessionData, Integer> MAX_FAKE_LAG = DataKey.SERVER.createVarInt("max_fake_lag", 0);
	DataKey<CommonSessionData, TVData> TV = DataKey.SERVER.create("tv", TVData.DATA_TYPE, () -> TVData.NONE);

	@AutoInit
	static void bootstrap() {
	}
}
