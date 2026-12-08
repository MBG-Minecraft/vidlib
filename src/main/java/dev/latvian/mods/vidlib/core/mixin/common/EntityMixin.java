package dev.latvian.mods.vidlib.core.mixin.common;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.latvian.mods.vidlib.core.api.VLBridge;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(Entity.class)
public abstract class EntityMixin {
	private Entity vl$self() {
		return (Entity) (Object) this;
	}

	@ModifyReturnValue(method = "collectAllColliders", at = @At("RETURN"))
	private static List<VoxelShape> vl$collectColliders(List<VoxelShape> parent, @Local(argsOnly = true) @Nullable Entity entity, @Local(argsOnly = true) Level level, @Local(argsOnly = true) AABB collisionBox) {
		var list = new ArrayList<VoxelShape>(0);
		VLBridge.collectShapesIntersecting.apply(level, entity, collisionBox, list);

		if (parent.isEmpty()) {
			return list;
		} else if (!list.isEmpty()) {
			list.addAll(0, parent);
			return list;
		} else {
			return parent;
		}
	}

	@ModifyReturnValue(method = "getGravity", at = @At("RETURN"))
	private double vl$getGravity(double original) {
		return original * VLBridge.getGravityModifier.applyAsDouble(vl$self());
	}

	@ModifyReturnValue(method = "belowNameDisplay", at = @At("RETURN"))
	private Component vl$belowNameDisplay(Component original) {
		return VLBridge.getBelowNameText.apply(vl$self(), original);
	}

	@Inject(method = "addPassenger", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableList;copyOf(Ljava/util/Collection;)Lcom/google/common/collect/ImmutableList;"))
	private void vl$addPassenger(Entity passenger, CallbackInfo ci, @Local List<Entity> list) {
		VLBridge.sortPassengers.accept(vl$self(), list);
	}

	@ModifyReturnValue(method = "pick", at = @At("RETURN"))
	private HitResult vl$pick(HitResult original, @Local(argsOnly = true) double range, @Local(argsOnly = true) float a, @Local(argsOnly = true) boolean withLiquids) {
		if (!(original instanceof BlockHitResult blockHit)) {
			return original;
		}

		var self = vl$self();
		var from = self.getEyePosition(a);
		var to = from.add(self.getViewVector(a).scale(range));
		var ctx = new ClipContext(from, to, ClipContext.Block.OUTLINE, withLiquids ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE, self);
		return VLBridge.clip.apply(self.level(), blockHit, ctx);
	}
}
