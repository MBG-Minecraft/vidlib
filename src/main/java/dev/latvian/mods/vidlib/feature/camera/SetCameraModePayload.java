package dev.latvian.mods.vidlib.feature.camera;

import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import net.minecraft.network.codec.ByteBufCodecs;

public record SetCameraModePayload(int mode) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<SetCameraModePayload> TYPE = CustomPayloadType.vidlib("set_camera_mode", ByteBufCodecs.VAR_INT.map(SetCameraModePayload::new, SetCameraModePayload::mode));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).setCameraMode(mode);
	}
}
