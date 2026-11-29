package dev.latvian.mods.vidlib.core.mixin.common;

import dev.latvian.mods.vidlib.core.api.VLBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TallGrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TallGrassBlock.class)
public class TallGrassBlockMixin {
	@Unique
	private static final VoxelShape VL$SHAPE = Block.column(12D, 0D, 7D);

	@Inject(method = "getShape", at = @At("HEAD"), cancellable = true)
	private void vl$getShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
		if (VLBridge.bypassPlantHitbox.apply(state, blockGetter, pos, context)) {
			cir.setReturnValue(Shapes.empty());
		} else if (VLBridge.isSmallPlantHitbox.test(blockGetter)) {
			cir.setReturnValue(VL$SHAPE.move(state.getOffset(pos)));
		}
	}
}
