package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.vidlib.feature.auto.AutoPacket;
import dev.latvian.mods.vidlib.feature.net.Context;
import dev.latvian.mods.vidlib.feature.net.SimplePayload;
import dev.latvian.mods.vidlib.feature.net.SimplePayloadType;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;

import java.util.List;

public record SyncServerDataPayload(List<DataMapValue<CommonSessionData>> update) implements SimplePayload {
	@AutoPacket
	public static final SimplePayloadType<SyncServerDataPayload> TYPE = SimplePayloadType.vidlib("sync_server_data", DataKey.SERVER.valueListStreamCodec.map(SyncServerDataPayload::new, SyncServerDataPayload::update));

	public SyncServerDataPayload(CommonSessionData ignored, List<DataMapValue<CommonSessionData>> update) {
		this(update);
	}

	@Override
	public SimplePayloadType<?> getType() {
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
		var session = ctx.commonSessionData();
		ctx.commonSessionData().dataMap.update(session, update);
	}
}
