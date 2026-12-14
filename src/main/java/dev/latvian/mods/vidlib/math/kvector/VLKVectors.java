package dev.latvian.mods.vidlib.math.kvector;

import dev.latvian.mods.klib.kvector.KVector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;

public interface VLKVectors {
	static void register(CustomRegistryTypeCollector<KVector> registry) {
		registry.register(FollowingPropKVector.TYPE);
	}
}
