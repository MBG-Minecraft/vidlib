package dev.latvian.mods.vidlib.feature.input;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.entity.PlayerInput;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;

import java.util.UUID;

public record SyncPlayerInputToClient(UUID player, PlayerInput input) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<SyncPlayerInputToClient> TYPE = CustomPayloadType.vidlib("sync_input_to_client", CompositeStreamCodec.of(
		KLibStreamCodecs.UUID, SyncPlayerInputToClient::player,
		PlayerInput.STREAM_CODEC, SyncPlayerInputToClient::input,
		SyncPlayerInputToClient::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public boolean allowDebugLogging() {
		return false;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).updateInput(ctx.level(), player, input);
	}
}
