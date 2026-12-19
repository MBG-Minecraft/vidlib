package dev.latvian.mods.vidlib.feature.screeneffect.fade;

import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;

public record ScreenFadePayload(Fade fade) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<ScreenFadePayload> TYPE = CustomPayloadType.vidlib("screen_fade", Fade.STREAM_CODEC.map(ScreenFadePayload::new, ScreenFadePayload::fade));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).setScreenFade(fade);
	}
}
