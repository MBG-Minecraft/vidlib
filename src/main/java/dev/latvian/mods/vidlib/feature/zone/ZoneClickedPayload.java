package dev.latvian.mods.vidlib.feature.zone;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.registry.Ref;
import dev.latvian.mods.vidlib.feature.platform.VLPlatformHelper;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record ZoneClickedPayload(Ref<Zone> zone, Vec3 pos, double distanceSq, Optional<Direction> direction, BlockPos blockPos) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<ZoneClickedPayload> TYPE = CustomPayloadType.vidlib("zone/clicked", CompositeStreamCodec.of(
		Zone.STREAM_CODEC, ZoneClickedPayload::zone,
		MCStreamCodecs.VEC3, ZoneClickedPayload::pos,
		ByteBufCodecs.DOUBLE, ZoneClickedPayload::distanceSq,
		ByteBufCodecs.optional(Direction.STREAM_CODEC), ZoneClickedPayload::direction,
		BlockPos.STREAM_CODEC, ZoneClickedPayload::blockPos,
		ZoneClickedPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		var vl = LevelSessionData.of(ctx);
		var hit = new ZoneHit(zone, vl.zones.getResolved(zone), pos, distanceSq, direction.orElse(null), blockPos);
		VLPlatformHelper.INSTANCE.playerClickedOnZone(ctx.player(), hit);
	}
}
