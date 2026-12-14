package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.vidlib.feature.auto.AutoPacket;
import dev.latvian.mods.vidlib.feature.net.Context;
import dev.latvian.mods.vidlib.feature.net.SimplePayload;
import dev.latvian.mods.vidlib.feature.net.SimplePayloadType;
import it.unimi.dsi.fastutil.ints.IntSet;

public record RefreshPropsPayload(int[] ids) implements SimplePayload {
	@AutoPacket
	public static final SimplePayloadType<RefreshPropsPayload> TYPE = SimplePayloadType.vidlib("prop/refresh", CompositeStreamCodec.of(
		KLibStreamCodecs.VAR_INT_ARRAY, RefreshPropsPayload::ids,
		RefreshPropsPayload::new
	));

	@Override
	public SimplePayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var props = ctx.levelSessionData().props;
		var idSet = IntSet.of(ids);
		props.levelProps.removeAll(PropRemoveType.REFRESH, prop -> !idSet.contains(prop.id));
	}
}
