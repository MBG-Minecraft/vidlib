package dev.latvian.mods.vidlib.feature.net;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.platform.PlatformModInfo;
import dev.latvian.mods.vidlib.feature.platform.CommonGameEngine;
import dev.latvian.mods.vidlib.feature.session.ServerSessionData;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.util.Util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record SyncVidLibConfigDataResponsePayload(
	int flags,
	Util.OS os,
	List<PlatformModInfo> modList
) implements CustomPayload {
	@AutoPacket(stage = AutoPacket.Stage.CONFIG, to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<SyncVidLibConfigDataResponsePayload> TYPE = CustomPayloadType.vidlib("sync_config_response", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, SyncVidLibConfigDataResponsePayload::flags,
		KLibStreamCodecs.anyEnum(Util.OS.values()), SyncVidLibConfigDataResponsePayload::os,
		KLibStreamCodecs.listOf(PlatformModInfo.STREAM_CODEC), SyncVidLibConfigDataResponsePayload::modList,
		SyncVidLibConfigDataResponsePayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var listener = (ServerConfigurationPacketListenerImpl) ctx.listener();
		var server = ctx.server();
		var session = ServerSessionData.of(server);
		var playerSession = session.getPlayer(listener.getOwner().id());

		var mods = new LinkedHashMap<String, PlatformModInfo>();

		for (var mod : modList) {
			mods.put(mod.id(), mod);
		}

		var map = Map.copyOf(mods);

		if (!CommonGameEngine.INSTANCE.handleClientModList(ctx, map)) {
			return;
		}

		playerSession.clientMods = map;

		ctx.finishTask(SyncVidLibDataTask.TYPE);
	}
}
