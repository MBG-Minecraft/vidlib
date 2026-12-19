package dev.latvian.mods.vidlib.feature.misc;

import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import net.minecraft.network.codec.StreamCodec;

public enum CloseScreenPayload implements CustomPayload {
	INSTANCE;

	@AutoPacket
	public static final CustomPayloadType<CloseScreenPayload> TYPE = CustomPayloadType.vidlib("close_screen", StreamCodec.unit(INSTANCE));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).closeScreen();
	}
}
