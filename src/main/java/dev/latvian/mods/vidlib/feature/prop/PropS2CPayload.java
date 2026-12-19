package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.network.codec.ByteBufCodecs;

public record PropS2CPayload(int prop, int packet, byte[] data) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<PropS2CPayload> TYPE = CustomPayloadType.vidlib("prop/s2c", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, PropS2CPayload::prop,
		ByteBufCodecs.VAR_INT, PropS2CPayload::packet,
		ByteBufCodecs.BYTE_ARRAY, PropS2CPayload::data,
		PropS2CPayload::new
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
