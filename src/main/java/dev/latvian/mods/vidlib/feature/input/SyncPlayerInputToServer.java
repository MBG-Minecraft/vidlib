package dev.latvian.mods.vidlib.feature.input;

import dev.latvian.mods.klib.entity.PlayerInput;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.entity.VLVehicle;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;

public record SyncPlayerInputToServer(PlayerInput input) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<SyncPlayerInputToServer> TYPE = CustomPayloadType.vidlib("sync_input_to_server", PlayerInput.STREAM_CODEC.map(SyncPlayerInputToServer::new, SyncPlayerInputToServer::input));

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
		PlayerSessionData.of(ctx).input = input;

		if (ctx.player().getVehicle() instanceof VLVehicle vehicle) {
			vehicle.setPilotInput(ctx.player(), input.flags());
		}
	}
}
