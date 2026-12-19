package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CollectionStreamCodecs;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import it.unimi.dsi.fastutil.ints.IntList;

public record RemovePropsPayload(IntList ids, PropRemoveType removeType) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<RemovePropsPayload> TYPE = CustomPayloadType.vidlib("prop/remove", CompositeStreamCodec.of(
		CollectionStreamCodecs.VAR_INT_LIST, RemovePropsPayload::ids,
		PropRemoveType.STREAM_CODEC, RemovePropsPayload::removeType,
		RemovePropsPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		if (ReplayProp.LIST != null) {
			return;
		}

		var props = LevelSessionData.of(ctx).props;

		for (var id : ids) {
			var prop = props.levelProps.get(id);

			if (prop != null) {
				prop.remove(removeType);
			}
		}
	}
}
