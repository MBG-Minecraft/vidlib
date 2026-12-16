package dev.latvian.mods.vidlib;

import dev.latvian.mods.klib.data.DataTypeRegistry;
import dev.latvian.mods.vidlib.feature.atmosphere.AtmospherePresets;
import dev.latvian.mods.vidlib.feature.atmosphere.SkyboxTextureId;
import dev.latvian.mods.vidlib.feature.camera.ScreenShake;
import dev.latvian.mods.vidlib.feature.client.RenderLightLayer;
import dev.latvian.mods.vidlib.feature.clothing.ClothingSet;
import dev.latvian.mods.vidlib.feature.clothing.PlayerClothing;
import dev.latvian.mods.vidlib.feature.decal.Decal;
import dev.latvian.mods.vidlib.feature.decal.DecalType;
import dev.latvian.mods.vidlib.feature.entity.EntitySnapshot;
import dev.latvian.mods.vidlib.feature.environment.FluidPlane;
import dev.latvian.mods.vidlib.feature.environment.FogOverride;
import dev.latvian.mods.vidlib.feature.explosion.ExplosionData;
import dev.latvian.mods.vidlib.feature.maptextureoverride.MapTextureOverrides;
import dev.latvian.mods.vidlib.feature.note.NoteVisibility;
import dev.latvian.mods.vidlib.feature.particle.ChancedParticle;
import dev.latvian.mods.vidlib.feature.plumbob.Plumbob;
import dev.latvian.mods.vidlib.feature.prop.PropType;
import dev.latvian.mods.vidlib.feature.prop.builtin.tv.TVData;
import dev.latvian.mods.vidlib.feature.screeneffect.dof.DepthOfFieldBlurMode;
import dev.latvian.mods.vidlib.feature.screeneffect.dof.DepthOfFieldShape;
import dev.latvian.mods.vidlib.feature.sound.PositionedSoundData;
import dev.latvian.mods.vidlib.feature.sound.SoundData;
import dev.latvian.mods.vidlib.feature.structure.StructureChanges;
import dev.latvian.mods.vidlib.feature.waypoint.Waypoint;
import dev.latvian.mods.vidlib.feature.zone.Anchor;
import dev.latvian.mods.vidlib.feature.zone.ZoneRenderType;
import dev.latvian.mods.vidlib.util.NameDrawType;

public interface VLDataTypes {
	static void register(DataTypeRegistry registry) {
		registry.register(ClothingSet.DATA_TYPE);
		registry.register(PlayerClothing.DATA_TYPE);
		registry.register(FogOverride.DATA_TYPE);
		registry.register(ChancedParticle.DATA_TYPE);
		registry.register(ChancedParticle.LIST_DATA_TYPE);
		registry.register(ZoneRenderType.DATA_TYPE);
		registry.register(Anchor.DATA_TYPE);
		registry.register(ScreenShake.DATA_TYPE);
		registry.register(PropType.DATA_TYPE);
		registry.register(ExplosionData.DATA_TYPE);
		registry.register(SoundData.DATA_TYPE);
		registry.register(PositionedSoundData.DATA_TYPE);
		registry.register(NameDrawType.DATA_TYPE);
		registry.register(EntitySnapshot.DATA_TYPE);
		registry.register(EntitySnapshot.LIST_DATA_TYPE);
		registry.register(Waypoint.DATA_TYPE);
		registry.register(Waypoint.LIST_DATA_TYPE);
		registry.register(MapTextureOverrides.DATA_TYPE);
		registry.register(DecalType.DATA_TYPE);
		registry.register(Decal.DATA_TYPE);
		registry.register(DepthOfFieldShape.DATA_TYPE);
		registry.register(DepthOfFieldBlurMode.DATA_TYPE);
		registry.register(RenderLightLayer.DATA_TYPE);
		registry.register(FluidPlane.DATA_TYPE);
		registry.register(SkyboxTextureId.DATA_TYPE);
		registry.register(AtmospherePresets.DATA_TYPE);
		registry.register(StructureChanges.DATA_TYPE);
		registry.register(Plumbob.DATA_TYPE);
		registry.register(NoteVisibility.DATA_TYPE);
		registry.register(TVData.DATA_TYPE);
	}
}
