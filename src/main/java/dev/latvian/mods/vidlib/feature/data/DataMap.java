package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.net.Context;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.S2CPacketConsumer;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.klib.util.LevelGameTimeProvider;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.UnknownNullability;
import org.jspecify.annotations.Nullable;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Supplier;

public class DataMap<K> {
	public final LevelGameTimeProvider commonData;
	public final K key;
	public final DataKeyStorage<K> storage;
	private final TrackedDataMapValue<K, ?>[] map;
	public DataMapOverrides.OverrideDataMap<K> overrides;
	private Optional<Object>[] superOverrides;

	public DataMap(CommonSessionData commonData, K key, DataKeyStorage<K> storage) {
		this.commonData = commonData;
		this.key = key;
		this.storage = storage;
		this.map = new TrackedDataMapValue[storage.all.size()];
		this.overrides = null;
		this.superOverrides = null;

		for (var type : storage.all.values()) {
			this.map[type.index()] = new TrackedDataMapValue<>(type, commonData.side);
		}
	}

	@SuppressWarnings("unchecked")
	<T> TrackedDataMapValue<K, T> init(DataKey<K, T> type) {
		return (TrackedDataMapValue<K, T>) map[type.index()];
	}

	public <T> T getActual(DataKey<K, T> type) {
		return init(type).value;
	}

	@UnknownNullability
	public <T> T get(DataKey<K, T> type) {
		if (superOverrides != null) {
			var v = superOverrides[type.index()];

			if (v != null) {
				return Cast.to(v.orElse(null));
			}
		}

		if (overrides != null) {
			var v = overrides.getOverride(type, commonData.getLevelGameTime());

			if (v != null) {
				return v;
			}
		}

		return getActual(type);
	}

	public <T> void set(DataKey<K, T> type, @Nullable T value) {
		init(type).set(value, true);
	}

	public <T> void reset(DataKey<K, T> type) {
		init(type).reset(true);
	}

	public void setSuperOverride(DataKey<K, ?> type, @Nullable Object value) {
		if (superOverrides == null) {
			superOverrides = new Optional[map.length];
		}

		superOverrides[type.index()] = Optional.ofNullable(value);
	}

	public void removeSuperOverride(DataKey<K, ?> type) {
		if (superOverrides != null && storage == type.storage()) {
			superOverrides[type.index()] = null;

			for (var value : superOverrides) {
				if (value != null) {
					return;
				}
			}

			superOverrides = null;
		}
	}

	public boolean hasSuperOverride(DataKey<K, ?> type) {
		return superOverrides != null && storage == type.storage() && superOverrides[type.index()] != null;
	}

	public void load(MinecraftServer server, Path path) {
		for (var v : map) {
			v.reset(false);
		}

		if (Files.exists(path)) {
			try (var in = Files.newInputStream(path)) {
				var data = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
				var ops = server.registryAccess().createSerializationContext(NbtOps.INSTANCE);

				for (var type : storage.saved.values()) {
					var tag = data.get(type.id());

					if (tag != null) {
						try {
							init(type).set(Cast.to(type.codec().parse(ops, tag).getOrThrow()), false);
						} catch (Exception ex) {
							VidLib.LOGGER.error("Failed to parse '" + type + "' from " + tag, ex);
						}
					}
				}
			} catch (Exception ex) {
				VidLib.LOGGER.error("Failed to load data from " + path, ex);
			}
		}
	}

	public void save(MinecraftServer server, Supplier<Path> pathSupplier) {
		boolean needsSave = false;

		for (var v : map) {
			if (v.save != v.changeCount && v.dataKey.save()) {
				needsSave = true;
				break;
			}
		}

		if (!needsSave) {
			return;
		}

		try {
			var path = pathSupplier.get();

			if (Files.notExists(path)) {
				Files.createDirectories(path.getParent());
			}

			var data = new CompoundTag();
			var ops = server.registryAccess().createSerializationContext(NbtOps.INSTANCE);

			for (var v : map) {
				if (v.dataKey.save() && v.value != null && !v.value.equals(v.defaultValue)) {
					try {
						data.put(v.dataKey.id(), v.dataKey.codec().encodeStart(ops, Cast.to(v.value)).getOrThrow());
					} catch (Exception ex) {
						VidLib.LOGGER.error("Failed to save " + v.dataKey + ": " + ex);
					}
				}
			}

			try (var out = Files.newOutputStream(path)) {
				NbtIo.writeCompressed(data, out);
			}

			for (var v : map) {
				v.save = v.changeCount;
			}
		} catch (Exception ex) {
			VidLib.LOGGER.error("Failed to save data", ex);
		}
	}

	public void update(CommonSessionData commonData, Context ctx, List<DataMapValue<K>> update, boolean init) {
		var registryAccess = ctx.level().registryAccess();

		for (var data : update) {
			if (data.key() != null) {
				init(data.key()).update(
					registryAccess,
					commonData.serverPlatformType,
					commonData,
					key,
					data.defaultValue(),
					data.value(),
					init
				);
			}
		}
	}

	public void s2cInit(RegistryAccess registryAccess, PlatformType platformType, S2CPacketConsumer target, BiFunction<K, List<DataMapValue<K>>, CustomPayload> factory) {
		var list = new ArrayList<DataMapValue<K>>();

		for (var v : map) {
			if (v.dataKey.sync()) {
				list.add(DataMapValue.create(registryAccess, platformType, v, true));
			}
		}

		if (!list.isEmpty()) {
			target.s2c(factory.apply(key, list));
		}
	}

	public void s2cSync(RegistryAccess registryAccess, PlatformType platformType, S2CPacketConsumer target, BiFunction<K, List<DataMapValue<K>>, CustomPayload> factory) {
		List<DataMapValue<K>> syncAll = null;

		for (var v : map) {
			if (v.sync != v.changeCount && v.dataKey.sync()) {
				v.sync = v.changeCount;

				if (syncAll == null) {
					syncAll = new ArrayList<>();
				}

				syncAll.add(DataMapValue.create(registryAccess, platformType, v, false));
			}
		}

		if (syncAll != null) {
			target.s2c(factory.apply(key, syncAll));
		}
	}
}
