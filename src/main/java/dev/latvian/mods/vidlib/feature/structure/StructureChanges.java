package dev.latvian.mods.vidlib.feature.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.klib.block.PositionedBlock;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.data.DataType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public record StructureChanges(List<PositionedBlock> modifications) {
	public static final StructureChanges EMPTY = new StructureChanges(List.of());

	public static final Codec<StructureChanges> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		PositionedBlock.CODEC.listOf().fieldOf("modifications").forGetter(StructureChanges::modifications)
	).apply(instance, StructureChanges::new));

	public static final StreamCodec<ByteBuf, StructureChanges> STREAM_CODEC = CompositeStreamCodec.of(
		PositionedBlock.LIST_STREAM_CODEC, StructureChanges::modifications,
		StructureChanges::new
	);

	public static final DataType<StructureChanges> DATA_TYPE = DataType.of("structure_changes", CODEC, STREAM_CODEC);
}
