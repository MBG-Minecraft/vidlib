package dev.latvian.mods.vidlib.core.api.bukkit;

import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.DiscardedPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Optional;

public interface VLClientboundCustomPayloadPacket {
	MethodHandle DISCARDED = findDiscarded();

	@SuppressWarnings("rawtypes")
	Map<Class<?>, Optional<StreamCodec>> CLASS_CACHE = new Reference2ObjectOpenHashMap<>();

	@Nullable
	private static MethodHandle findDiscarded() {
		try {
			var bukkitConstructorType = MethodType.methodType(void.class, Identifier.class, byte[].class);
			return MethodHandles.lookup().findConstructor(DiscardedPayload.class, bukkitConstructorType);
		} catch (Exception ignored) {
			return null;
		}
	}

	@SuppressWarnings("rawtypes")
	private static Optional<StreamCodec> findCodec(Class<?> cls) {
		synchronized (CLASS_CACHE) {
			return CLASS_CACHE.computeIfAbsent(cls, VLClientboundCustomPayloadPacket::findCodec0);
		}
	}

	@SuppressWarnings("rawtypes")
	private static Optional<StreamCodec> findCodec0(Class<?> cls) {
		for (var field : cls.getDeclaredFields()) {
			if (field.getType() == StreamCodec.class && Modifier.isStatic(field.getModifiers())) {
				try {
					return Optional.ofNullable((StreamCodec) MethodHandles.lookup().unreflectGetter(field).invokeExact());
				} catch (Throwable ignored) {
				}
			}
		}

		return Optional.empty();
	}

	@SuppressWarnings({"unchecked", "SimplifyOptionalCallChains"})
	static CustomPacketPayload wrap(CustomPacketPayload payload) {
		if (DISCARDED == null || payload instanceof DiscardedPayload || payload.type().id().getNamespace().equals("minecraft")) {
			return payload;
		}

		var buf = Unpooled.buffer();

		try {
			var codec = findCodec(payload.getClass()).orElse(null);

			if (codec != null) {
				codec.encode(buf, payload);
			}

			var id = payload.type().id();
			var data = new byte[buf.readableBytes()];
			buf.readBytes(data);
			return (CustomPacketPayload) DISCARDED.invokeExact(id, data);
		} catch (Throwable ignored) {
			return payload;
		} finally {
			buf.release();
		}
	}
}
