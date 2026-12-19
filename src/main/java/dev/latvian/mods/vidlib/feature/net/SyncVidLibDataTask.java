package dev.latvian.mods.vidlib.feature.net;

import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.PlatformType;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.function.Consumer;

public class SyncVidLibDataTask implements ConfigurationTask {
	public static final ConfigurationTask.Type TYPE = new ConfigurationTask.Type("vidlib:sync");

	public final MinecraftServer server;
	public final PlatformType platformType;

	public SyncVidLibDataTask(Context ctx) {
		this.server = ctx.server();
		this.platformType = PlatformHelper.INSTANCE.getPlatform();
	}

	@Override
	public void start(Consumer<Packet<?>> connection) {
		int flags = 0;
		var dimensions = new ArrayList<ResourceKey<Level>>();

		for (var level : server.getAllLevels()) {
			dimensions.add(level.dimension());
		}

		connection.accept(new ClientboundCustomPayloadPacket(new SyncVidLibConfigDataPayload(
			flags,
			platformType,
			dimensions
		)));
	}

	@Override
	public ConfigurationTask.Type type() {
		return TYPE;
	}
}
