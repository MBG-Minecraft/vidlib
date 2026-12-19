package dev.latvian.mods.vidlib.feature.net;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.level.Level;

import java.util.List;

public record SyncVidLibConfigDataPayload(
	int flags,
	PlatformType platformType,
	List<ResourceKey<Level>> dimensions
) implements CustomPayload {
	@AutoPacket(stage = AutoPacket.Stage.CONFIG)
	public static final CustomPayloadType<SyncVidLibConfigDataPayload> TYPE = CustomPayloadType.vidlib("sync_config", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, SyncVidLibConfigDataPayload::flags,
		PlatformType.STREAM_CODEC, SyncVidLibConfigDataPayload::platformType,
		KLibStreamCodecs.listOf(MCStreamCodecs.DIMENSION), SyncVidLibConfigDataPayload::dimensions,
		SyncVidLibConfigDataPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var commonData = CommonSessionData.of(ctx);

		for (var dim : dimensions) {
			commonData.getLevel(dim);
		}

		int responseFlags = 0;

		ctx.send(new SyncVidLibConfigDataResponsePayload(
			responseFlags,
			Util.getPlatform(),
			PlatformHelper.INSTANCE.getModList()
		));
	}
}
