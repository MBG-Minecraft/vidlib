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
import java.util.function.UnaryOperator;

public class DataKey<K, T> {
	@FunctionalInterface
	public interface UpdateCallback<K, T> {
		void onUpdate(CommonSessionData commonData, K key, T value);
	}

	public static final DataKeyStorage<CommonSessionData> SERVER = new DataKeyStorage<>("server");
	public static final DataKeyStorage<LevelSessionData<?>> LEVEL = new DataKeyStorage<>("level");
	public static final DataKeyStorage<PlayerSessionData> PLAYER = new DataKeyStorage<>("player");

	public static class Builder<K, T> {
		private final DataKey<K, T> key;

		Builder(DataKeyStorage<K> storage, String id, @Nullable DataType<T> type, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, @Nullable Supplier<@Nullable T> defaultValueSupplier) {
			this.key = new DataKey<>(storage, id);
			key.type = type;
			key.codec = codec;
			key.streamCodec = streamCodec;
			key.defaultValueSupplier = defaultValueSupplier;
			key.save = true;
			key.sync = true;
			key.allowClientUpdates = false;
			key.skipLogging = false;
			key.preProcess = null;
		}

		public Builder<K, T> noSave() {
			key.save = false;
			return this;
		}

		public Builder<K, T> noSync() {
			key.sync = false;
			return this;
		}

		public Builder<K, T> allowClientUpdates() {
			key.allowClientUpdates = true;
			return this;
		}

		public Builder<K, T> skipLogging() {
			key.skipLogging = true;
			return this;
		}

		public Builder<K, T> preProcess(UnaryOperator<T> preProcess) {
			key.preProcess = preProcess;
			return this;
		}

		public DataKey<K, T> build() {
			key.storage.all.put(key.id, key);

			if (key.save) {
				key.storage.saved.put(key.id, key);
			}

			if (key.sync) {
				key.storage.synced.put(key.id, key);
			}

			return key;
		}
	}

	private final DataKeyStorage<K> storage;
	private final int index;
	private final String id;
	private @Nullable Supplier<@Nullable T> defaultValueSupplier;
	private @Nullable DataType<T> type;
	private Codec<T> codec;
	private StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
	private boolean save;
	private boolean sync;
	private List<UpdateCallback<K, T>> onReceived;
	private boolean allowClientUpdates;
	private boolean skipLogging;
	private @Nullable UnaryOperator<T> preProcess;

	private DataKey(DataKeyStorage<K> storage, String id) {
		this.storage = storage;
		this.index = storage.all.size();
		this.id = id;
	}

	public DataKeyStorage<K> storage() {
		return storage;
	}

	public int index() {
		return index;
	}

	public String id() {
		return id;
	}

	@Override
	public String toString() {
		return storage + "/" + id;
	}

	@Nullable
	public T getDefaultValue() {
		return defaultValueSupplier == null ? null : defaultValueSupplier.get();
	}

	public Codec<T> codec() {
		return codec;
	}

	public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
		return streamCodec;
	}

	public boolean save() {
		return save;
	}

	public boolean sync() {
		return sync;
	}

	public void addUpdateListener(UpdateCallback<K, T> onReceived) {
		if (this.onReceived == null) {
			this.onReceived = new ArrayList<>(1);
		}

		this.onReceived.add(onReceived);
	}

	public boolean allowClientUpdates() {
		return allowClientUpdates;
	}

	public boolean skipLogging() {
		return skipLogging;
	}

	@Nullable
	public T process(T value) {
		return value == null || preProcess == null ? value : preProcess.apply(value);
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

	public void onUpdate(CommonSessionData commonData, K key, T value) {
		if (onReceived != null) {
			for (var listener : onReceived) {
				listener.onUpdate(commonData, key, value);
			}
		}
	}
}
