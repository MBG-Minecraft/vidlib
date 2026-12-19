package dev.latvian.mods.vidlib.feature.chunks;

import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.StreamCodec;

public record PlayReloadChunksPayload() implements CustomPayload {

	public static final PlayReloadChunksPayload INSTANCE = new PlayReloadChunksPayload();

	@AutoPacket
	public static final CustomPayloadType<PlayReloadChunksPayload> TYPE = CustomPayloadType.vidlib("reload_chunks", StreamCodec.unit(INSTANCE));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		Minecraft.getInstance().levelExtractor.allChanged();
	}
}
