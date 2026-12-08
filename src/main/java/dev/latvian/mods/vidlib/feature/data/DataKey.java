package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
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
		private final DataType<T> type;
		private final @Nullable Supplier<@Nullable T> defaultValueSupplier;
		private boolean save;
		private boolean sync;
		private boolean allowClientUpdates;
		private boolean skipLogging;

		Builder(DataKeyStorage<K> storage, String id, DataType<T> type, @Nullable Supplier<@Nullable T> defaultValueSupplier) {
			this.storage = storage;
			this.id = id;
			this.type = type;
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
				save,
				sync,
				new ArrayList<>(0),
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
	public final DataType<T> type;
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
		DataType<T> type,
		boolean save,
		boolean sync,
		List<UpdateCallback<K, T>> onReceived,
		boolean allowClientUpdates,
		boolean skipLogging
	) {
		this.storage = storage;
		this.index = index;
		this.id = id;
		this.defaultValueSupplier = defaultValueSupplier;
		this.type = type;
		this.save = save;
		this.sync = sync;
		this.onReceived = onReceived;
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
}
