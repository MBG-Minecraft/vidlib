package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.network.codec.ByteBufCodecs;

public record PausePropPayload(int id, boolean paused) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<PausePropPayload> TYPE = CustomPayloadType.vidlib("prop/pause", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, PausePropPayload::id,
		ByteBufCodecs.BOOL, PausePropPayload::paused,
		PausePropPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var props = LevelSessionData.of(ctx).props;
		var prop = props.levelProps.get(id);

		if (prop != null) {
			prop.paused = paused;
		}
	}
}
