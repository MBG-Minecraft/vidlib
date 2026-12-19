package dev.latvian.mods.vidlib.math.knumber;

import dev.latvian.mods.klib.knumber.KNumberVariables;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;

public record SyncGlobalNumberVariablesPayload(KNumberVariables variables) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<SyncGlobalNumberVariablesPayload> TYPE = CustomPayloadType.vidlib("sync_global_number_variables", KNumberVariables.STREAM_CODEC.map(SyncGlobalNumberVariablesPayload::new, SyncGlobalNumberVariablesPayload::variables));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		CommonSessionData.of(ctx).globalVariables.replace(variables);
	}
}
