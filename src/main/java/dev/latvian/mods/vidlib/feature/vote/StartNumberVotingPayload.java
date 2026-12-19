package dev.latvian.mods.vidlib.feature.vote;

import dev.latvian.mods.klib.codec.CollectionStreamCodecs;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;

public record StartNumberVotingPayload(CompoundTag extraData, Component title, Component subtitle, int max, IntList unavailable, boolean closeOnVote) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<StartNumberVotingPayload> TYPE = CustomPayloadType.vidlib("start_number_vote", CompositeStreamCodec.of(
		MCStreamCodecs.COMPOUND_TAG, StartNumberVotingPayload::extraData,
		ComponentSerialization.TRUSTED_STREAM_CODEC, StartNumberVotingPayload::title,
		ComponentSerialization.TRUSTED_STREAM_CODEC, StartNumberVotingPayload::subtitle,
		ByteBufCodecs.VAR_INT, StartNumberVotingPayload::max,
		CollectionStreamCodecs.VAR_INT_LIST, StartNumberVotingPayload::unavailable,
		ByteBufCodecs.BOOL, StartNumberVotingPayload::closeOnVote,
		StartNumberVotingPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		if (CommonSessionData.of(ctx).isReplay) {
			return;
		}

		VLFeatures.of(ctx).openNumberVotingScreen(extraData, title, subtitle, max, unavailable, closeOnVote);
	}
}
