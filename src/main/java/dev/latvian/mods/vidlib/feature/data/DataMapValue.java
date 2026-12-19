package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.platform.PlatformType;
import net.minecraft.core.RegistryAccess;
import org.jspecify.annotations.Nullable;

public record DataMapValue<K>(DataKey<K, ?> key, @Nullable Object defaultValue, @Nullable Object value) {
	public static <K> DataMapValue<K> direct(DataKey<K, ?> key, @Nullable Object defaultValue, @Nullable Object value) {
		return new DataMapValue<>(key, defaultValue, value);
	}

	public static <K, T> DataMapValue<K> create(RegistryAccess registryAccess, PlatformType platformType, TrackedDataMapValue<K, T> tracked, boolean defaultValue) {
		return new DataMapValue<>(
			tracked.dataKey,
			defaultValue ? tracked.dataKey.encode(registryAccess, platformType, tracked.defaultValue) : null,
			tracked.dataKey.encode(registryAccess, platformType, tracked.value)
		);
	}
}
