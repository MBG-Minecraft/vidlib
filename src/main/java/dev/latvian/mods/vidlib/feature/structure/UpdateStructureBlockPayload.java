package dev.latvian.mods.vidlib.feature.structure;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.net.AutoPacket;
import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.CustomPayloadType;
import dev.latvian.mods.klib.util.ID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

public record UpdateStructureBlockPayload(Identifier id, BlockPos localPos, BlockState state) implements CustomPayload {
	@AutoPacket
	public static final CustomPayloadType<UpdateStructureBlockPayload> TYPE = CustomPayloadType.vidlib("update_structure_block", CompositeStreamCodec.of(
		ID.STREAM_CODEC, UpdateStructureBlockPayload::id,
		BlockPos.STREAM_CODEC, UpdateStructureBlockPayload::localPos,
		MCStreamCodecs.BLOCK_STATE, UpdateStructureBlockPayload::state,
		UpdateStructureBlockPayload::new
	));

	@Override
	public CustomPayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		if (StructureStorage.updateRuntime(id, localPos, state)) {
			StructureRenderer.softRedrawAll();
		}
	}
}
