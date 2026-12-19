package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.network.codec.ByteBufCodecs;

public record PropC2SPayload(int prop, int packet, byte[] data) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<PropC2SPayload> TYPE = CustomPayloadType.vidlib("prop/c2s", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, PropC2SPayload::prop,
		ByteBufCodecs.VAR_INT, PropC2SPayload::packet,
		ByteBufCodecs.BYTE_ARRAY, PropC2SPayload::data,
		PropC2SPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var props = LevelSessionData.of(ctx).props;
		var prop = props.levelProps.get(prop());

		if (prop != null) {
			var packet = prop.type.getPacket(packet());

			if (packet != null) {
				packet.packet().handle(prop, ctx, data);
			}
		}
	}
}
