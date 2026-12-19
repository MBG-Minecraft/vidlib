package dev.latvian.mods.vidlib.feature.cutscene;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.knumber.KNumberVariables;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.registry.Ref;
import dev.latvian.mods.vidlib.feature.VLFeatures;
import net.minecraft.server.permissions.Permissions;

public record PreviewCutscenePayload(Ref<Cutscene> cutscene, KNumberVariables variables) implements CustomPayload {
	@AutoPacket(to = AutoPacket.To.SERVER)
	public static final CustomPayloadType<PreviewCutscenePayload> TYPE = CustomPayloadType.vidlib("preview_cutscene", CompositeStreamCodec.of(
		Cutscene.DATA_TYPE.streamCodec(), PreviewCutscenePayload::cutscene,
		KNumberVariables.STREAM_CODEC, PreviewCutscenePayload::variables,
		PreviewCutscenePayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		if (ctx.player().permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
			VLFeatures.of(ctx).playCutscene(cutscene, variables);
		}
	}
}
