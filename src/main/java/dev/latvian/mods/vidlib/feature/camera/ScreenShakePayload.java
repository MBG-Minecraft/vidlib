package dev.latvian.mods.vidlib.feature.camera;

import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;

public record ScreenShakePayload(ScreenShake shake) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<ScreenShakePayload> TYPE = CustomPayloadType.vidlib("screen_shake", ScreenShake.STREAM_CODEC.map(ScreenShakePayload::new, ScreenShakePayload::shake));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).screenShake(shake);
	}
}
