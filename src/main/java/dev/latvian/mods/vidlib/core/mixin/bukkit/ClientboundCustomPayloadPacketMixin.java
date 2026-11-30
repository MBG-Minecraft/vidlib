package dev.latvian.mods.vidlib.core.mixin.bukkit;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Optional;

@Mixin(ClientboundCustomPayloadPacket.class)
public class ClientboundCustomPayloadPacketMixin {

	@Unique
	private static final Constructor<?> vl$DISCARDED = vl$findDiscarded();

	@SuppressWarnings("unchecked")
	@ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, name = "payload")
	private static CustomPacketPayload vl$wrap(CustomPacketPayload payload) {
		if (vl$DISCARDED == null || payload instanceof DiscardedPayload
			|| payload.getClass().getName().startsWith("net.minecraft.network.protocol.common.custom.")) {
			return payload;
		}

		var buf = Unpooled.buffer();
		try {
			vl$findCodec(payload.getClass()).ifPresent(codec -> ((StreamCodec<ByteBuf, Object>) codec).encode(buf, payload));
			var data = new byte[buf.readableBytes()];
			buf.readBytes(data);
			return (CustomPacketPayload) vl$DISCARDED.newInstance(payload.type().id(), data);
		} catch (Exception ex) {
			return payload;
		} finally {
			buf.release();
		}
	}

	@Unique
	private static Constructor<?> vl$findDiscarded() {
		for (var constructor : DiscardedPayload.class.getDeclaredConstructors()) {
			var params = constructor.getParameterTypes();
			if (params.length == 2 && params[1] == byte[].class) {
				return constructor;
			}
		}

		return null;
	}

	@Unique
	private static Optional<StreamCodec<?, ?>> vl$findCodec(Class<?> cls) {
		for (var field : cls.getDeclaredFields()) {
			if (field.getType() == StreamCodec.class && Modifier.isStatic(field.getModifiers())) {
				try {
					field.setAccessible(true);
					return Optional.of((StreamCodec<?, ?>) field.get(null));
				} catch (ReflectiveOperationException ignored) {
				}
			}
		}

		return Optional.empty();
	}
}
