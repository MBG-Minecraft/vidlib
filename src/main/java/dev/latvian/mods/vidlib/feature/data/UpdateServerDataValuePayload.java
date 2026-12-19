package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;

import java.util.List;

public record UpdateServerDataValuePayload(List<DataMapValue<CommonSessionData>> update) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<UpdateServerDataValuePayload> TYPE = CustomPayloadType.vidlib("update_server_data_value", CompositeStreamCodec.of(
		DataKey.SERVER.valueSyncListStreamCodec, UpdateServerDataValuePayload::update,
		UpdateServerDataValuePayload::new
	));

	public UpdateServerDataValuePayload(Void ignored, List<DataMapValue<CommonSessionData>> update) {
		this(update);
	}

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		if (ctx.isAdmin()) {
			var dataMap = CommonSessionData.of(ctx).dataMap;

			for (var u : update) {
				if (u.key() != null) {
					dataMap.set(u.key(), Cast.to(u.value()));
				}
			}
		}
	}
}
