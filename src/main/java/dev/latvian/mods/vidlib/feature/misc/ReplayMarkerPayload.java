package dev.latvian.mods.vidlib.feature.misc;

import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.replay.api.ReplayMarkerData;
import dev.latvian.mods.vidlib.feature.VLFeatures;

public record ReplayMarkerPayload(ReplayMarkerData data) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<ReplayMarkerPayload> TYPE = CustomPayloadType.vidlib("replay_marker", ReplayMarkerData.STREAM_CODEC.map(ReplayMarkerPayload::new, ReplayMarkerPayload::data));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).marker(data);
	}
}
