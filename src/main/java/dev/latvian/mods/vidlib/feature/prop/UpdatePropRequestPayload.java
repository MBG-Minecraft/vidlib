package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.entity.PlayerTarget;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.network.codec.ByteBufCodecs;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;

public record UpdatePropRequestPayload(int id, byte[] update) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<UpdatePropRequestPayload> TYPE = CustomPayloadType.vidlib("prop/update_request", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, UpdatePropRequestPayload::id,
		ByteBufCodecs.BYTE_ARRAY, UpdatePropRequestPayload::update,
		UpdatePropRequestPayload::new
	));

	@Nullable
	public static UpdatePropRequestPayload of(Prop prop, Collection<PropData<?, ?>> keys) {
		var data = new ArrayList<PropDataEntry>(keys.size());

		for (var key : keys) {
			var entry = prop.type.reverseData().get(key);

			if (entry != null) {
				data.add(entry);
			}
		}

		var update = prop.isRemoved() ? null : prop.getDataUpdates(data);

		if (update != null) {
			return new UpdatePropRequestPayload(prop.id, update);
		}

		return null;
	}

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		if (ctx.isAdmin()) {
			var prop = LevelSessionData.of(ctx).props.levelProps.get(id);

			if (prop != null) {
				prop.update(ctx.level().registryAccess(), update, false);
				PlayerTarget.of(ctx.level()).s2c(new UpdatePropPayload(id, update));
			}
		}
	}
}
