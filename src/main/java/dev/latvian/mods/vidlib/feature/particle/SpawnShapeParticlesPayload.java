package dev.latvian.mods.vidlib.feature.particle;

import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.particle.ShapeParticleOptions;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.Map;

public record SpawnShapeParticlesPayload(Map<ShapeParticleOptions, List<BlockPos>> map) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<SpawnShapeParticlesPayload> TYPE = CustomPayloadType.vidlib("spawn_shape_particles", KLibStreamCodecs.unboundedMap(ShapeParticleOptions.STREAM_CODEC, KLibStreamCodecs.listOf(BlockPos.STREAM_CODEC)).map(SpawnShapeParticlesPayload::new, SpawnShapeParticlesPayload::map));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public boolean allowDebugLogging() {
		return false;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).shapeParticles(map);
	}
}
