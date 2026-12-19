package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.List;

public record InitLevelDataPayload(ResourceKey<Level> dimension, List<DataMapValue<LevelSessionData<?>>> update) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<InitLevelDataPayload> TYPE = CustomPayloadType.vidlib("init_level_data", CompositeStreamCodec.of(
		MCStreamCodecs.DIMENSION, InitLevelDataPayload::dimension,
		DataKey.LEVEL.valueInitListStreamCodec, InitLevelDataPayload::update,
		InitLevelDataPayload::new
	));

	public InitLevelDataPayload(LevelSessionData<?> data, List<DataMapValue<LevelSessionData<?>>> update) {
		this(data.dimension, update);
	}

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var session = CommonSessionData.of(ctx);
		session.getLevel(dimension).dataMap.update(session, ctx, update, true);
	}
}
