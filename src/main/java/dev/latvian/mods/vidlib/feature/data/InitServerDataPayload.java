package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;

import java.util.List;

public record InitServerDataPayload(List<DataMapValue<CommonSessionData>> update) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<InitServerDataPayload> TYPE = CustomPayloadType.vidlib("init_server_data", CompositeStreamCodec.of(
		DataKey.SERVER.valueInitListStreamCodec, InitServerDataPayload::update,
		InitServerDataPayload::new
	));

	public InitServerDataPayload(CommonSessionData ignored, List<DataMapValue<CommonSessionData>> update) {
		this(update);
	}

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var session = CommonSessionData.of(ctx);
		session.dataMap.update(session, ctx, update, true);
	}
}
