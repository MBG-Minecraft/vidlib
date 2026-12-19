package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
import net.minecraft.server.permissions.Permissions;

import java.util.List;
import java.util.UUID;

public record UpdatePlayerDataValuePayload(UUID uuid, List<DataMapValue<PlayerSessionData>> update) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<UpdatePlayerDataValuePayload> TYPE = CustomPayloadType.vidlib("update_player_data_value", CompositeStreamCodec.of(
		KLibStreamCodecs.UUID, UpdatePlayerDataValuePayload::uuid,
		DataKey.PLAYER.valueSyncListStreamCodec, UpdatePlayerDataValuePayload::update,
		UpdatePlayerDataValuePayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var dataMap = CommonSessionData.of(ctx).getPlayer(uuid).dataMap;

		for (var u : update) {
			if (u.key() != null && (u.key().allowClientUpdates() && ctx.player().getUUID().equals(uuid) || ctx.player().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))) {
				dataMap.set(u.key(), Cast.to(u.value()));
			}
		}
	}
}
