package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.List;

public record UpdateLevelDataValuePayload(ResourceKey<Level> dimension, List<DataMapValue<LevelSessionData<?>>> update) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<UpdateLevelDataValuePayload> TYPE = CustomPayloadType.vidlib("update_level_data_value", CompositeStreamCodec.of(
		MCStreamCodecs.DIMENSION, UpdateLevelDataValuePayload::dimension,
		DataKey.LEVEL.valueSyncListStreamCodec, UpdateLevelDataValuePayload::update,
		UpdateLevelDataValuePayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		if (ctx.isAdmin()) {
			var dataMap = CommonSessionData.of(ctx).getLevel(dimension).dataMap;

			for (var u : update) {
				if (u.key() != null) {
					dataMap.set(u.key(), Cast.to(u.value()));
				}
			}
		}
	}
}
