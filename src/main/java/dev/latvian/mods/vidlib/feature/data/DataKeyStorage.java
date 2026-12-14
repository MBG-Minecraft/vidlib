package dev.latvian.mods.vidlib.feature.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.data.DataTypes;
import dev.latvian.mods.klib.util.UnitSupplier;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.feature.codec.VLStreamCodecs;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class DataKeyStorage<K> {
	public final String name;
	public final Map<String, DataKey<K, ?>> all;
	public final Map<String, DataKey<K, ?>> saved;
	final Map<String, DataKey<K, ?>> synced;
	public final StreamCodec<RegistryFriendlyByteBuf, DataMapValue<K>> valueStreamCodec;
	public final StreamCodec<RegistryFriendlyByteBuf, List<DataMapValue<K>>> valueListStreamCodec;
	public final Codec<DataKey<K, ?>> dataKeyCodec;
	public final StreamCodec<ByteBuf, DataKey<K, ?>> dataKeyStreamCodec;

	public DataKeyStorage(String name) {
		this.name = name;
		this.all = new Object2ObjectLinkedOpenHashMap<>();
		this.saved = new Object2ObjectOpenHashMap<>();
		this.synced = new Object2ObjectOpenHashMap<>();

		this.valueStreamCodec = new StreamCodec<>() {
			private final DataMapValue<K> invalidValue = new DataMapValue<>(null, null);

			@Override
			public DataMapValue<K> decode(RegistryFriendlyByteBuf buf) {
				var id = buf.readUtf();
				var key = synced.get(id);

				var decoded = VLStreamCodecs.decode(buf);

				if (key == null) {
					VidLib.LOGGER.error("Data type with id " + id + " not found. Available types in '" + DataKeyStorage.this.name + "': " + synced.keySet());
					return invalidValue;
				}

				var value = decoded.value();

				if (decoded.bytes() != null) {
					value = VLStreamCodecs.decodeValue(buf, key.streamCodec(), decoded.bytes());
				}

				return new DataMapValue<>(key, value);
			}

			@Override
			public void encode(RegistryFriendlyByteBuf buf, DataMapValue<K> dataMapValue) {
				buf.writeUtf(dataMapValue.key().id());
				VLStreamCodecs.encode(buf, dataMapValue.key().streamCodec(), dataMapValue.value());
			}
		};

		this.valueListStreamCodec = KLibStreamCodecs.listOf(valueStreamCodec);

		this.dataKeyCodec = Codec.STRING.comapFlatMap(key -> {
			var dataKey = all.get(key);

			if (dataKey != null) {
				return DataResult.success(dataKey);
			} else {
				return DataResult.error(() -> name + " data key '" + key + "' not found");
			}
		}, DataKey::id);

		this.dataKeyStreamCodec = ByteBufCodecs.STRING_UTF8.map(s -> {
			var dataKey = all.get(s);

			if (dataKey != null) {
				return dataKey;
			} else {
				throw new NullPointerException("Data key '" + s + "' not found");
			}
		}, DataKey::id);
	}

	public <T> DataKey.Builder<K, T> builder(String id, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, @Nullable Supplier<@Nullable T> defaultValue) {
		return new DataKey.Builder<>(this, id, null, codec, streamCodec, defaultValue);
	}

	public <T> DataKey.Builder<K, T> builder(String id, DataType<T> type, @Nullable Supplier<@Nullable T> defaultValue) {
		return new DataKey.Builder<>(this, id, type, type.codec(), type.streamCodec(), defaultValue);
	}

	public <T> DataKey<K, T> create(String id, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, @Nullable Supplier<@Nullable T> defaultValue) {
		return builder(id, codec, streamCodec, defaultValue).build();
	}

	public <T> DataKey<K, T> create(String id, DataType<T> type, @Nullable Supplier<@Nullable T> defaultValue) {
		return builder(id, type, defaultValue).build();
	}

	public DataKey<K, Boolean> createBoolean(String id, boolean defaultValue) {
		return create(id, DataTypes.BOOL, UnitSupplier.of(defaultValue));
	}

	public DataKey<K, Boolean> createEphemeralBoolean(String id, boolean defaultValue) {
		return builder(id, DataTypes.BOOL, UnitSupplier.of(defaultValue)).noSave().build();
	}

	public DataKey<K, Integer> createInt(String id, int defaultValue) {
		return create(id, DataTypes.INT, UnitSupplier.of(defaultValue));
	}

	public DataKey<K, Integer> createVarInt(String id, int defaultValue) {
		return create(id, DataTypes.VAR_INT, UnitSupplier.of(defaultValue));
	}

	public DataKey<K, Long> createLong(String id, long defaultValue) {
		return create(id, DataTypes.LONG, UnitSupplier.of(defaultValue));
	}

	public DataKey<K, Long> createVarLong(String id, long defaultValue) {
		return create(id, DataTypes.VAR_LONG, UnitSupplier.of(defaultValue));
	}

	public DataKey<K, Integer> createTicks(String id, int defaultValue) {
		return create(id, DataTypes.TICKS, UnitSupplier.of(defaultValue));
	}

	public DataKey<K, Float> createFloat(String id, float defaultValue) {
		return create(id, DataTypes.FLOAT, UnitSupplier.of(defaultValue));
	}

	public DataKey<K, Double> createDouble(String id, double defaultValue) {
		return create(id, DataTypes.DOUBLE, UnitSupplier.of(defaultValue));
	}

	public DataKey<K, String> createString(String id, String defaultValue) {
		return create(id, DataTypes.STRING, UnitSupplier.of(defaultValue));
	}

	public <E> DataKey<K, E> createEnum(String id, DataType<E> type, E defaultValue) {
		return create(id, type, UnitSupplier.of(defaultValue));
	}

	@Override
	public String toString() {
		return name;
	}
}
