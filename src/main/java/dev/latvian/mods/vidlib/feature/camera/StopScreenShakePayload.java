package dev.latvian.mods.vidlib.feature.camera;

import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import net.minecraft.network.codec.StreamCodec;

public enum StopScreenShakePayload implements CustomPayload {
	INSTANCE;

	@AutoPacket
	public static final CustomPayloadType<StopScreenShakePayload> TYPE = CustomPayloadType.vidlib("stop_screen_shake", StreamCodec.unit(INSTANCE));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).stopScreenShake();
	}
}
