package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public record PropInteractionPayload(int id, int button, Vec3 pos, Direction side) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<PropInteractionPayload> TYPE = CustomPayloadType.vidlib("prop/interaction", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, PropInteractionPayload::id,
		ByteBufCodecs.VAR_INT, PropInteractionPayload::button,
		MCStreamCodecs.VEC3, PropInteractionPayload::pos,
		Direction.STREAM_CODEC, PropInteractionPayload::side,
		PropInteractionPayload::new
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
			prop.onServerInteraction((ServerPlayer) ctx.player(), button, pos, side);
		}
	}
}
