package dev.latvian.mods.vidlib.core.mixin.bukkit;

import dev.latvian.mods.vidlib.core.api.bukkit.VLClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ClientboundCustomPayloadPacket.class)
public class ClientboundCustomPayloadPacketMixin {
	@ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, name = "payload")
	private static CustomPacketPayload vl$wrap(CustomPacketPayload payload) {
		return VLClientboundCustomPayloadPacket.wrap(payload);
	}
}
