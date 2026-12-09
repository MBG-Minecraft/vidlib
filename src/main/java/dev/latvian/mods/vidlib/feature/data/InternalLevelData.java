package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.vidlib.feature.atmosphere.AtmospherePresets;
import dev.latvian.mods.vidlib.feature.auto.AutoInit;
import dev.latvian.mods.vidlib.feature.environment.FluidPlane;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import dev.latvian.mods.vidlib.feature.waypoint.Waypoint;
import dev.latvian.mods.vidlib.feature.zone.Anchor;
import net.minecraft.world.attribute.EnvironmentAttributeMap;
import org.jspecify.annotations.Nullable;

import java.util.List;

public interface InternalLevelData {
	DataKey<LevelSessionData<?>, EnvironmentAttributeMap> ATMOSPHERE = DataKey.LEVEL.create("atmosphere", AtmospherePresets.DATA_TYPE, () -> EnvironmentAttributeMap.EMPTY);
	DataKey<LevelSessionData<?>, Anchor> ANCHOR = DataKey.LEVEL.create("anchor", Anchor.DATA_TYPE, () -> Anchor.NONE);
	DataKey<LevelSessionData<?>, List<Waypoint>> WAYPOINTS = DataKey.LEVEL.create("waypoints", Waypoint.LIST_DATA_TYPE, List::of);
	DataKey<LevelSessionData<?>, @Nullable FluidPlane> FLUID_PLANE = DataKey.LEVEL.create("fluid_plane", FluidPlane.DATA_TYPE, null);
	DataKey<LevelSessionData<?>, Boolean> ICE_MELTS = DataKey.LEVEL.createBoolean("ice_melts", true);
	DataKey<LevelSessionData<?>, Boolean> BLOCK_GRAVITY = DataKey.LEVEL.createBoolean("block_gravity", true);
	DataKey<LevelSessionData<?>, Boolean> SMALL_PLANT_HITBOX = DataKey.LEVEL.createBoolean("small_plant_hitbox", true);
	DataKey<LevelSessionData<?>, Boolean> SOFT_BARRIERS = DataKey.LEVEL.createBoolean("soft_barriers", true);

	@AutoInit
	static void bootstrap() {
	}
}
