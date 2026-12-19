package dev.latvian.mods.vidlib.feature.sound;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.knumber.KNumberVariables;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;

public record SoundPayload(PositionedSoundData data, KNumberVariables variables) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<SoundPayload> TYPE = CustomPayloadType.vidlib("sound", CompositeStreamCodec.of(
		PositionedSoundData.STREAM_CODEC, SoundPayload::data,
		KNumberVariables.STREAM_CODEC, SoundPayload::variables,
		SoundPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).playGlobalSound(data, variables);
	}
}
