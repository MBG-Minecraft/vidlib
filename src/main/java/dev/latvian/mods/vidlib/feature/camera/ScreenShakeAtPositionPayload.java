package dev.latvian.mods.vidlib.feature.camera;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.phys.Vec3;

public record ScreenShakeAtPositionPayload(ScreenShake shake, Vec3 position, double maxDistance) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<ScreenShakeAtPositionPayload> TYPE = CustomPayloadType.vidlib("screen_shake_at_position", CompositeStreamCodec.of(
		ScreenShake.STREAM_CODEC, ScreenShakeAtPositionPayload::shake,
		MCStreamCodecs.VEC3, ScreenShakeAtPositionPayload::position,
		ByteBufCodecs.DOUBLE, ScreenShakeAtPositionPayload::maxDistance,
		ScreenShakeAtPositionPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).screenShake(shake, position, maxDistance);
	}
}
