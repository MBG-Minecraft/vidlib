package dev.latvian.mods.vidlib.feature.bulk;

import dev.latvian.mods.klib.bulk.BulkLevelModification;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.registry.Ref;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import net.minecraft.core.SectionPos;
import net.minecraft.network.codec.ByteBufCodecs;

public record SectionModifiedPayload(boolean undoable, SectionPos section, Ref<BulkLevelModification> modification) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<SectionModifiedPayload> TYPE = CustomPayloadType.vidlib("section_modified", CompositeStreamCodec.of(
		ByteBufCodecs.BOOL, SectionModifiedPayload::undoable,
		MCStreamCodecs.SECTION_POS, SectionModifiedPayload::section,
		BulkLevelModification.REGISTRY.streamCodec(), SectionModifiedPayload::modification,
		SectionModifiedPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		LevelSessionData.of(ctx.level()).bulkModify(ctx.level(), undoable, modification);
	}
}
