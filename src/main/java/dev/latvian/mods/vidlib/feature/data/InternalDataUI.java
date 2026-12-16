package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.feature.clothing.PlayerClothingImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.BooleanImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.Color4ImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.EnumImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.StringImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.TextComponentImBuilder;
import dev.latvian.mods.vidlib.feature.imgui.builder.TextureImBuilder;
import dev.latvian.mods.vidlib.feature.skin.SkinTextureImBuilder;
import dev.latvian.mods.vidlib.util.NameDrawType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = VidLib.ID, value = Dist.CLIENT)
public interface InternalDataUI {
	@SubscribeEvent(priority = EventPriority.LOW)
	static void server(DataKeyConfigUIEvent.Server event) {
		event.addGroup("VidLib");
		event.addImmutable(InternalServerData.PLATFORM, "Server Platform", () -> new EnumImBuilder<>(PlatformType.VALUES));
		event.addBoolean(InternalServerData.HIDE_PLUMBOBS, "Hide Plumbobs");
		event.addEnum(InternalServerData.NAME_DRAW_TYPE, "Name Draw Type", NameDrawType.VALUES);
		event.addDouble(InternalServerData.NAME_DRAW_MIN_DIST, "Name Draw Min Dist", 0D, 500D);
		event.addDouble(InternalServerData.NAME_DRAW_MID_DIST, "Name Draw Mid Dist", 0D, 500D);
		event.addDouble(InternalServerData.NAME_DRAW_MAX_DIST, "Name Draw Max Dist", 0D, 500D);
		event.addFloat(InternalServerData.NAME_DRAW_MIN_SIZE, "Name Draw Min Size", 0F, 2F);
		event.addBoolean(InternalServerData.NAME_MUST_SEE, "Name Must See");
		event.add(InternalServerData.MAP_TEXTURE_OVERRIDES, "Map Texture Overrides", null);
		event.addInt(InternalServerData.MIN_FAKE_LAG, "Min Fake Lag", 0, 1000);
		event.addInt(InternalServerData.MAX_FAKE_LAG, "Max Fake Lag", 0, 1000);
		event.addImmutable(InternalServerData.TV, "TV", null);
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	static void level(DataKeyConfigUIEvent.Level event) {
		event.addGroup("VidLib");
		event.add(InternalLevelData.ATMOSPHERE, "Atmosphere", null);
		event.add(InternalLevelData.ANCHOR, "Anchor", null);
		event.add(InternalLevelData.WAYPOINTS, "Waypoints", null);
		event.add(InternalLevelData.FLUID_PLANE, "Fluid Plane", null);
		event.addBoolean(InternalLevelData.ICE_MELTS, "Ice Melts");
		event.addBoolean(InternalLevelData.BLOCK_GRAVITY, "Block Gravity");
		event.addBoolean(InternalLevelData.SMALL_PLANT_HITBOX, "Small Plant Hitbox");
		event.addBoolean(InternalLevelData.SOFT_BARRIERS, "Soft Barriers");
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	static void player(DataKeyConfigUIEvent.Player event) {
		event.addGroup("VidLib");
		event.addImmutable(InternalPlayerData.ONLINE, "Online", BooleanImBuilder.TYPE);
		event.addImmutable(InternalPlayerData.STAFF, "Staff", BooleanImBuilder.TYPE);
		event.addImmutable(InternalPlayerData.TALENT, "Talent", BooleanImBuilder.TYPE);
		event.addImmutable(InternalPlayerData.AFK, "AFK", BooleanImBuilder.TYPE);
		event.addImmutable(InternalPlayerData.NAME, "Name", StringImBuilder.TYPE);
		event.addBoolean(InternalPlayerData.CAN_FLY, "Can Fly");
		event.addBoolean(InternalPlayerData.SUSPENDED, "Suspended");
		event.add(InternalPlayerData.NICKNAME, "Nickname", TextComponentImBuilder.TYPE);
		event.add(InternalPlayerData.PLUMBOB, "Plumbob", null);
		event.add(InternalPlayerData.CLOTHING, "Clothing", PlayerClothingImBuilder.TYPE);
		event.add(InternalPlayerData.SKIN_OVERRIDE, "Skin Override", SkinTextureImBuilder.TYPE);
		event.add(InternalPlayerData.CAPE_OVERRIDE, "Cape Override", TextureImBuilder.ALL);
		event.add(InternalPlayerData.ELYTRA_OVERRIDE, "Elytra Override", TextureImBuilder.ALL);
		event.addFloat(InternalPlayerData.FLIGHT_SPEED_MOD, "Flight Speed Mod", 0F, 20F);
		event.add(InternalPlayerData.GLOW_COLOR, "Glow Color", Color4ImBuilder.TYPE);
		event.addBoolean(InternalPlayerData.TRANSLUCENT, "Translucent");
		event.addFloat(InternalPlayerData.BRIGHTNESS_OVERRIDE, "Brightness Override", 0F, 1F);
		event.addBoolean(InternalPlayerData.HARDCORE_HEARTS, "Hardcore Hearts");
	}
}
