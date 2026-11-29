package dev.latvian.mods.vidlib.core.mixin.common;

import dev.latvian.mods.vidlib.core.api.VLBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(DoublePlantBlock.class)
public class DoublePlantBlockMixin extends VegetationBlock {
	@Unique
	private static final VoxelShape VL$SHAPE_UPPER = Block.column(12D, -16D, 5D); // 5

	@Unique
	private static final VoxelShape VL$SHAPE_LOWER = Block.column(12D, 0D, 21D); // 16

	public DoublePlantBlockMixin(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context) {
		if (VLBridge.bypassPlantHitbox.apply(state, blockGetter, pos, context)) {
			return Shapes.empty();
		} else if (VLBridge.isSmallPlantHitbox.test(blockGetter)) {
			return (state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? VL$SHAPE_UPPER : VL$SHAPE_LOWER).move(state.getOffset(pos));
		} else {
			return super.getShape(state, blockGetter, pos, context);
		}
	}
}
