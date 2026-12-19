package dev.latvian.mods.vidlib.feature.session;

import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;

import java.util.UUID;

public record RemovePlayerDataPayload(UUID player) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<RemovePlayerDataPayload> TYPE = CustomPayloadType.vidlib("remove_player_data", KLibStreamCodecs.UUID.map(RemovePlayerDataPayload::new, RemovePlayerDataPayload::player));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		CommonSessionData.of(ctx).removePlayer(player);
	}
}
