package dev.latvian.mods.vidlib.feature.particle.physics;

import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;

public record TestPhysicsParticlesPayload(PhysicsParticlesDisplayData data) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<TestPhysicsParticlesPayload> TYPE = CustomPayloadType.vidlib("physics_particles/test", PhysicsParticlesDisplayData.STREAM_CODEC.map(TestPhysicsParticlesPayload::new, TestPhysicsParticlesPayload::data));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		if (ctx.isAdmin()) {
			VLFeatures.of(ctx.level()).physicsParticles(data, ctx.level().getGameTime());
		}
	}
}
