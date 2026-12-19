package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;

public record RemoveAllPropsPayload(PropRemoveType removeType) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<RemoveAllPropsPayload> TYPE = CustomPayloadType.vidlib("prop/remove_all", CompositeStreamCodec.of(
		PropRemoveType.STREAM_CODEC, RemoveAllPropsPayload::removeType,
		RemoveAllPropsPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var props = LevelSessionData.of(ctx).props;
		props.levelProps.removeAll(removeType);
	}
}
