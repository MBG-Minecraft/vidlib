package dev.latvian.mods.vidlib.core.mixin.common;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.latvian.mods.vidlib.core.api.VLBridge;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.waypoints.WaypointTransmitter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WaypointTransmitter.class)
public interface WaypointTransmitterMixin {
	@ModifyReturnValue(method = "doesSourceIgnoreReceiver", at = @At("RETURN"))
	private static boolean vl$doesSourceIgnoreReceiver(boolean originallyIgnored, LivingEntity source) {
		if (!(source instanceof ServerPlayer)) {
			return originallyIgnored;
		}

		boolean tracked = VLBridge.isTrackedByLocatorBar.test(source, !originallyIgnored);
		return originallyIgnored || !tracked;
	}
}