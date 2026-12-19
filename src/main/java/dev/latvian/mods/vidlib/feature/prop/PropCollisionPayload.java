package dev.latvian.mods.vidlib.feature.prop;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public record PropCollisionPayload(int id, Vec3 pos, boolean inside) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<PropCollisionPayload> TYPE = CustomPayloadType.vidlib("prop/collision", CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, PropCollisionPayload::id,
		MCStreamCodecs.VEC3, PropCollisionPayload::pos,
		ByteBufCodecs.BOOL, PropCollisionPayload::inside,
		PropCollisionPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var props = LevelSessionData.of(ctx).props;
		var prop = props.levelProps.get(id);

		if (prop != null) {
			prop.onServerCollision((ServerPlayer) ctx.player(), pos, inside);
		}
	}
}
