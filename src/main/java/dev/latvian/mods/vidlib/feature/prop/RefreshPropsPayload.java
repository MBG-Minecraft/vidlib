package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import it.unimi.dsi.fastutil.ints.IntSet;

public record RefreshPropsPayload(int[] ids) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<RefreshPropsPayload> TYPE = CustomPayloadType.vidlib("prop/refresh", CompositeStreamCodec.of(
		KLibStreamCodecs.VAR_INT_ARRAY, RefreshPropsPayload::ids,
		RefreshPropsPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var props = LevelSessionData.of(ctx).props;
		var idSet = IntSet.of(ids);
		props.levelProps.removeAll(PropRemoveType.REFRESH, prop -> !idSet.contains(prop.id));
	}
}
