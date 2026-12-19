package dev.latvian.mods.vidlib.feature.misc;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import net.minecraft.network.codec.ByteBufCodecs;

public record EntityBrightnessOverridePayload(int entityId, int override) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<EntityBrightnessOverridePayload> TYPE = CustomPayloadType.vidlib("entity_brightness_override", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, EntityBrightnessOverridePayload::entityId,
		ByteBufCodecs.INT, EntityBrightnessOverridePayload::override,
		EntityBrightnessOverridePayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).setEntityBrightnessOverride(entityId, override);
	}
}
