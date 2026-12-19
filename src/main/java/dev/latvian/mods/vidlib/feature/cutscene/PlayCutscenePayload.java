package dev.latvian.mods.vidlib.feature.cutscene;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.knumber.KNumberVariables;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.registry.Ref;
import dev.latvian.mods.vidlib.feature.VLFeatures;

public record PlayCutscenePayload(Ref<Cutscene> cutscene, KNumberVariables variables) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<PlayCutscenePayload> TYPE = CustomPayloadType.vidlib("cutscene/play", CompositeStreamCodec.of(
		Cutscene.DATA_TYPE.streamCodec(), PlayCutscenePayload::cutscene,
		KNumberVariables.STREAM_CODEC, PlayCutscenePayload::variables,
		PlayCutscenePayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		VLFeatures.of(ctx).playCutscene(cutscene, variables);
	}
}
