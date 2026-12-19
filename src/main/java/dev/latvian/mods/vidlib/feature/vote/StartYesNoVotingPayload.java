package dev.latvian.mods.vidlib.feature.vote;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;

public record StartYesNoVotingPayload(CompoundTag extraData, Component title, Component subtitle, Component yesLabel, Component noLabel, boolean closeOnVote) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<StartYesNoVotingPayload> TYPE = CustomPayloadType.vidlib("start_yes_no_voting", CompositeStreamCodec.of(
		MCStreamCodecs.COMPOUND_TAG, StartYesNoVotingPayload::extraData,
		ComponentSerialization.TRUSTED_STREAM_CODEC, StartYesNoVotingPayload::title,
		ComponentSerialization.TRUSTED_STREAM_CODEC, StartYesNoVotingPayload::subtitle,
		ComponentSerialization.TRUSTED_STREAM_CODEC, StartYesNoVotingPayload::yesLabel,
		ComponentSerialization.TRUSTED_STREAM_CODEC, StartYesNoVotingPayload::noLabel,
		ByteBufCodecs.BOOL, StartYesNoVotingPayload::closeOnVote,
		StartYesNoVotingPayload::new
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

		VLFeatures.of(ctx).openYesNoVotingScreen(extraData, title, subtitle, yesLabel, noLabel, closeOnVote);
	}
}
