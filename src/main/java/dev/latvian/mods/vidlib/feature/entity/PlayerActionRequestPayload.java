package dev.latvian.mods.vidlib.feature.entity;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.data.DataTypes;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import net.minecraft.world.InteractionHand;

public record PlayerActionRequestPayload(PlayerActionType action, InteractionHand hand) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<PlayerActionRequestPayload> TYPE = CustomPayloadType.vidlib("player_action_request", CompositeStreamCodec.of(
		PlayerActionType.STREAM_CODEC, PlayerActionRequestPayload::action,
		DataTypes.HAND.streamCodec(), PlayerActionRequestPayload::hand,
		PlayerActionRequestPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		PlayerActionHandler.handle(ctx.player(), action, true);
	}
}
