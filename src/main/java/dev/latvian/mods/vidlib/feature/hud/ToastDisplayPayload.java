package dev.latvian.mods.vidlib.feature.hud;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;

public record ToastDisplayPayload(String uniqueId, long displayTime, Component title, Component description) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<ToastDisplayPayload> TYPE = CustomPayloadType.video("toast/display", CompositeStreamCodec.of(
		ByteBufCodecs.STRING_UTF8, ToastDisplayPayload::uniqueId,
		ByteBufCodecs.VAR_LONG, ToastDisplayPayload::displayTime,
		ComponentSerialization.STREAM_CODEC, ToastDisplayPayload::title,
		ComponentSerialization.STREAM_CODEC, ToastDisplayPayload::description,
		ToastDisplayPayload::new
	));

	public ToastDisplayPayload(Component title, Component description) {
		this("", 5000L, title, description);
	}

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).toast(uniqueId, displayTime, title, description);
	}
}
