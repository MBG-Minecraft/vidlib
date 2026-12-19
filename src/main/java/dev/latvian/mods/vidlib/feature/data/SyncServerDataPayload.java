package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;

import java.util.List;

public record SyncServerDataPayload(List<DataMapValue<CommonSessionData>> update) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<SyncServerDataPayload> TYPE = CustomPayloadType.vidlib("sync_server_data", CompositeStreamCodec.of(
		DataKey.SERVER.valueSyncListStreamCodec, SyncServerDataPayload::update,
		SyncServerDataPayload::new
	));

	public SyncServerDataPayload(CommonSessionData ignored, List<DataMapValue<CommonSessionData>> update) {
		this(update);
	}

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public boolean allowDebugLogging() {
		for (var u : update) {
			if (u.key() != null && !u.key().skipLogging()) {
				return true;
			}
		}

		return false;
	}

	@Override
	public void handle(Context ctx) {
		var session = CommonSessionData.of(ctx);
		session.dataMap.update(session, ctx, update, false);
	}
}
