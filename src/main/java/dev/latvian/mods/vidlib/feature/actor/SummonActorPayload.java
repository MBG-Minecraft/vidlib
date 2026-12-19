package dev.latvian.mods.vidlib.feature.actor;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import net.minecraft.world.phys.Vec3;

public record SummonActorPayload(ActorParticleOptions options, Vec3 pos) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<SummonActorPayload> TYPE = CustomPayloadType.vidlib("summon_actor", CompositeStreamCodec.of(
		ActorParticleOptions.STREAM_CODEC, SummonActorPayload::options,
		MCStreamCodecs.VEC3, SummonActorPayload::pos,
		SummonActorPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		ctx.level().addParticle(options, true, true, pos.x, pos.y, pos.z, 0D, 0D, 0D);
	}
}
