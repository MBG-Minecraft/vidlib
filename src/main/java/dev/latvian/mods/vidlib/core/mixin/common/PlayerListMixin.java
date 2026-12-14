package dev.latvian.mods.vidlib.core.mixin.common;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.latvian.mods.vidlib.core.api.VLBridge;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = PlayerList.class, priority = 1100) // After KLib's PlayerListMixin
public abstract class PlayerListMixin {
	@Shadow
	@Final
	private List<ServerPlayer> players;

	@WrapOperation(method = "placeNewPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getDisplayName()Lnet/minecraft/network/chat/Component;"))
	private Component vl$getName(ServerPlayer instance, Operation<Component> original) {
		return Component.literal(instance.getScoreboardName());
	}

	@Inject(method = "sendLevelInfo", at = @At("RETURN"))
	private void vl$sendLevelInfo(ServerPlayer player, ServerLevel level, CallbackInfo ci) {
		VLBridge.sendLevelInfo.accept(player, level);
	}

	@Inject(method = "placeNewPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V", ordinal = 3))
	private void klib$placeNewPlayer(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
		VLBridge.syncServerPlayer.accept(player, true);
	}

	@Inject(method = "reloadResources", at = @At("RETURN"))
	private void klib$reloadResources(CallbackInfo ci) {
		for (var player : players) {
			VLBridge.syncServerPlayer.accept(player, false);
		}
	}
}
