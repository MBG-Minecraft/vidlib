package dev.latvian.mods.vidlib.core.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.latvian.mods.vidlib.core.api.client.VLGameRenderer;
import dev.latvian.mods.vidlib.feature.canvas.Canvas;
import dev.latvian.mods.vidlib.feature.platform.ClientGameEngine;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = GameRenderer.class, priority = 1002)
public abstract class GameRendererMixin implements VLGameRenderer {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Shadow
	@Final
	private List<Identifier> requestedPostEffects;

	@Unique
	private boolean vl$bobViewport;

	@ModifyArg(method = "bobHurt", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotateDegrees(Lcom/mojang/math/Axis;F)V", ordinal = 2), index = 1)
	private float vl$bobHurtTiltAmount(float original) {
		return ClientGameEngine.INSTANCE.overrideCameraHurtTilt(original);
	}

	@ModifyReturnValue(method = "nightVisionScale", at = @At("RETURN"))
	private static float vl$getNightVisionStrength(float original, @Local(argsOnly = true, name = "camera") LivingEntity camera, @Local(argsOnly = true, name = "a") float a) {
		return ClientGameEngine.INSTANCE.overrideNightVisionScale(camera, a, original);
	}

	@Inject(method = "shouldRenderBlockOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;"), cancellable = true)
	private void vl$hideGui(CallbackInfoReturnable<Boolean> cir) {
		if (ClientGameEngine.INSTANCE.hideBlockOutline(minecraft)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
	private void vl$bobViewport(CallbackInfo ci) {
		vl$bobViewport = true;
	}

	@Inject(method = "renderItemInHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
	private void vl$bobItem(CameraRenderState cameraState, PlayerRenderState playerState, com.mojang.renderpearl.api.textures.GpuTextureView target, CallbackInfo ci) {
		vl$bobViewport = false;
	}

	@Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
	private void vl$bobView(CameraRenderState cameraState, PoseStack poseStack, CallbackInfo ci) {
		if (vl$bobViewport) {
			ci.cancel();
		}
	}

	@Inject(method = "update", at = @At("RETURN"))
	private void vl$update(DeltaTracker deltaTracker, CallbackInfo ci) {
		Canvas.appendPostEffects(minecraft, requestedPostEffects);
	}
}
