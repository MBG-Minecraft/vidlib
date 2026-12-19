package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.klib.util.Side;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import net.minecraft.core.RegistryAccess;
import org.jspecify.annotations.Nullable;

public class TrackedDataMapValue<K, T> {
	public final DataKey<K, T> dataKey;
	public T defaultValue;
	public T value;
	public int save;
	public int sync;
	public int changeCount;

	public TrackedDataMapValue(DataKey<K, T> dataKey, Side side) {
		this.dataKey = dataKey;
		this.defaultValue = side.isServer() || dataKey.isTrusted() ? dataKey.getDefaultValue() : null;
		this.value = defaultValue;
		this.save = -1;
		this.sync = -1;
		this.changeCount = -1;
	}

	public void setChanged() {
		if (changeCount == Integer.MAX_VALUE) {
			changeCount = 0;
		} else {
			changeCount++;
		}
	}

	public void set(@Nullable T update, boolean changed) {
		value = dataKey.process(update);

		if (changed) {
			setChanged();
		}
	}

	public void reset(boolean changed) {
		if (value != defaultValue) {
			value = defaultValue;

			if (changed) {
				setChanged();
			}
		}
	}

	public void update(CommonSessionData commonData, K key, T defaultValueUpdate, T valueUpdate, boolean init) {
		if (init) {
			defaultValue = defaultValueUpdate;
		}

		value = valueUpdate;

		if (!init) {
			dataKey.onUpdate(commonData, key, Cast.to(value));
		}
	}

	public void update(RegistryAccess registryAccess, PlatformType platformType, CommonSessionData commonData, K key, Object defaultValueUpdate, Object valueUpdate, boolean init) {
		update(
			commonData,
			key,
			init ? dataKey.decode(registryAccess, platformType, defaultValueUpdate) : null,
			dataKey.decode(registryAccess, platformType, valueUpdate),
			init
		);
	}
}
