package dev.latvian.mods.vidlib.feature.structure;

import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.util.ID;
import dev.latvian.mods.vidlib.feature.auto.AutoPacket;
import dev.latvian.mods.vidlib.feature.net.Context;
import dev.latvian.mods.vidlib.feature.net.SimplePayload;
import dev.latvian.mods.vidlib.feature.net.SimplePayloadType;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public record UpdateStructureBlockPayload(Identifier id, BlockPos localPos, BlockState state) implements SimplePayload {
	public static final StreamCodec<ByteBuf, BlockState> BLOCK_STATE = new StreamCodec<>() {
		@Override
		public BlockState decode(ByteBuf buf) {
			return Block.BLOCK_STATE_REGISTRY.byId(VarInt.read(buf));
		}

		@Override
		public void encode(ByteBuf buf, BlockState state) {
			VarInt.write(buf, Block.BLOCK_STATE_REGISTRY.getId(state));
		}
	};

	@AutoPacket
	public static final SimplePayloadType<UpdateStructureBlockPayload> TYPE = SimplePayloadType.vidlib("update_structure_block", CompositeStreamCodec.of(
		ID.STREAM_CODEC, UpdateStructureBlockPayload::id,
		BlockPos.STREAM_CODEC, UpdateStructureBlockPayload::localPos,
		BLOCK_STATE, UpdateStructureBlockPayload::state,
		UpdateStructureBlockPayload::new
	));

	@Override
	public SimplePayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		if (StructureStorage.updateRuntime(id, localPos, state)) {
			StructureRenderer.redrawAll();
		}
	}
}
