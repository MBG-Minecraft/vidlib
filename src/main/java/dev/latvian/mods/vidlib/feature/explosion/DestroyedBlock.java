package dev.latvian.mods.vidlib.feature.explosion;

import dev.latvian.mods.klib.block.PositionedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jspecify.annotations.NonNull;

public record DestroyedBlock(BlockPos pos, BlockState state, int dx, int dy, int dz, float inside, MutableBoolean destroyed) implements Comparable<DestroyedBlock> {
	@Override
	public int compareTo(@NonNull DestroyedBlock o) {
		return Double.compare(inside, o.inside);
	}

	public PositionedBlock toPositionedBlock() {
		return new PositionedBlock(pos, state);
	}
}
