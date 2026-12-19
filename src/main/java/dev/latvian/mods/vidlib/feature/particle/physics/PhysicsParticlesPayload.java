package dev.latvian.mods.vidlib.feature.particle.physics;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import net.minecraft.network.codec.ByteBufCodecs;

public record PhysicsParticlesPayload(PhysicsParticlesDisplayData data, long spawnTime) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<PhysicsParticlesPayload> TYPE = CustomPayloadType.vidlib("physics_particles/data", CompositeStreamCodec.of(
		PhysicsParticlesDisplayData.STREAM_CODEC, PhysicsParticlesPayload::data,
		ByteBufCodecs.VAR_LONG, PhysicsParticlesPayload::spawnTime,
		PhysicsParticlesPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).physicsParticles(data, spawnTime);
	}
}
