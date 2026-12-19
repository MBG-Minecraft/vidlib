package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.network.codec.ByteBufCodecs;
import org.jspecify.annotations.Nullable;

public record UpdatePropPayload(int id, byte[] update) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<UpdatePropPayload> TYPE = CustomPayloadType.vidlib("prop/update", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, UpdatePropPayload::id,
		ByteBufCodecs.BYTE_ARRAY, UpdatePropPayload::update,
		UpdatePropPayload::new
	));

	@Nullable
	public static UpdatePropPayload of(Prop prop) {
		var update = prop.isRemoved() ? null : prop.getDataUpdates(false);

		if (update != null) {
			return new UpdatePropPayload(prop.id, update);
		}

		return null;
	}

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var prop = LevelSessionData.of(ctx).props.levelProps.get(id);

		if (prop != null) {
			prop.update(ctx.level().registryAccess(), update, false);
		}
	}
}
