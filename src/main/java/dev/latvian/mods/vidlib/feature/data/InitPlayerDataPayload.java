package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;

import java.util.List;
import java.util.UUID;

public record InitPlayerDataPayload(UUID player, List<DataMapValue<PlayerSessionData>> update) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<InitPlayerDataPayload> TYPE = CustomPayloadType.vidlib("init_player_data", CompositeStreamCodec.of(
		KLibStreamCodecs.UUID, InitPlayerDataPayload::player,
		DataKey.PLAYER.valueInitListStreamCodec, InitPlayerDataPayload::update,
		InitPlayerDataPayload::new
	));

	public InitPlayerDataPayload(PlayerSessionData data, List<DataMapValue<PlayerSessionData>> update) {
		this(data.uuid, update);
	}

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var session = CommonSessionData.of(ctx);
		session.getPlayer(player).dataMap.update(session, ctx, update, true);
	}
}
