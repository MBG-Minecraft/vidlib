package dev.latvian.mods.vidlib.feature.misc;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;

public record InfoBarOverridePayload(int bar, Component text) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<InfoBarOverridePayload> TYPE = CustomPayloadType.vidlib("info_bar/override", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, InfoBarOverridePayload::bar,
		ComponentSerialization.TRUSTED_STREAM_CODEC, InfoBarOverridePayload::text,
		InfoBarOverridePayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).setInfoBarText(bar, text);
	}
}
