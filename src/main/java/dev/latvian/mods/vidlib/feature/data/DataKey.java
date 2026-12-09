package dev.latvian.mods.vidlib.feature.data;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class DataKey<K, T> {
	@FunctionalInterface
	public interface UpdateCallback<K, T> {
		void onUpdate(CommonSessionData commonData, K key, T value);
	}

	public static final DataKeyStorage<CommonSessionData> SERVER = new DataKeyStorage<>("server");
	public static final DataKeyStorage<LevelSessionData<?>> LEVEL = new DataKeyStorage<>("level");
	public static final DataKeyStorage<PlayerSessionData> PLAYER = new DataKeyStorage<>("player");

	public static class Builder<K, T> {
		private final DataKeyStorage<K> storage;
		private final String id;
		private final @Nullable DataType<T> type;
		private final Codec<T> codec;
		private final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
		private final @Nullable Supplier<@Nullable T> defaultValueSupplier;
		private boolean save;
		private boolean sync;
		private boolean allowClientUpdates;
		private boolean skipLogging;

		Builder(DataKeyStorage<K> storage, String id, @Nullable DataType<T> type, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, @Nullable Supplier<@Nullable T> defaultValueSupplier) {
			this.storage = storage;
			this.id = id;
			this.type = type;
			this.codec = codec;
			this.streamCodec = streamCodec;
			this.defaultValueSupplier = defaultValueSupplier;
			this.save = true;
			this.sync = true;
			this.allowClientUpdates = false;
			this.skipLogging = false;
		}

		public Builder<K, T> noSave() {
			this.save = false;
			return this;
		}

		public Builder<K, T> noSync() {
			this.sync = false;
			return this;
		}

		public Builder<K, T> allowClientUpdates() {
			this.allowClientUpdates = true;
			return this;
		}

		public Builder<K, T> skipLogging() {
			this.skipLogging = true;
			return this;
		}

		public DataKey<K, T> build() {
			var dataType = new DataKey<>(
				storage,
				storage.all.size(),
				id,
				defaultValueSupplier,
				type,
				codec,
				streamCodec,
				save,
				sync,
				allowClientUpdates,
				skipLogging
			);

			storage.all.put(id, dataType);

			if (save) {
				storage.saved.put(id, dataType);
			}

			if (sync) {
				storage.synced.put(id, dataType);
			}

			return dataType;
		}
	}

	public final DataKeyStorage<K> storage;
	public final int index;
	public final String id;
	public final @Nullable Supplier<@Nullable T> defaultValueSupplier;
	public final @Nullable DataType<T> type;
	public final Codec<T> codec;
	public final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
	public final boolean save;
	public final boolean sync;
	public final List<UpdateCallback<K, T>> onReceived;
	public final boolean allowClientUpdates;
	public final boolean skipLogging;

	private DataKey(
		DataKeyStorage<K> storage,
		int index,
		String id,
		@Nullable Supplier<@Nullable T> defaultValueSupplier,
		@Nullable DataType<T> type,
		Codec<T> codec,
		StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec,
		boolean save,
		boolean sync,
		boolean allowClientUpdates,
		boolean skipLogging
	) {
		this.storage = storage;
		this.index = index;
		this.id = id;
		this.defaultValueSupplier = defaultValueSupplier;
		this.type = type;
		this.codec = codec;
		this.streamCodec = streamCodec;
		this.save = save;
		this.sync = sync;
		this.onReceived = new ArrayList<>(0);
		this.allowClientUpdates = allowClientUpdates;
		this.skipLogging = skipLogging;
	}

	@Override
	public String toString() {
		return storage + "/" + id;
	}

	public void addUpdateListener(UpdateCallback<K, T> onReceived) {
		this.onReceived.add(onReceived);
	}

	@Nullable
	public T getDefaultValue() {
		return defaultValueSupplier == null ? null : defaultValueSupplier.get();
	}

	@Nullable
	public Number toNumber(T value) {
		return value instanceof Number n ? n : type == null ? null : type.toNumber(value);
	}

	public boolean hasCommand() {
		return type != null;
	}

	public ArgumentType<?> argument(CommandBuildContext ctx) {
		return type.argument(ctx);
	}

	public T get(CommandContext<CommandSourceStack> ctx, String name) throws CommandSyntaxException {
		return type.get(ctx, name);
	}
}
