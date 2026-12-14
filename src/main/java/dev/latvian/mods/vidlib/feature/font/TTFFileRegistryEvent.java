package dev.latvian.mods.vidlib.feature.font;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class TTFFileRegistryEvent extends CustomRegistryTypeEvent<TTFFile> {
	public TTFFileRegistryEvent(CustomRegistryTypeCollector<TTFFile> callback) {
		super(callback);
	}
}
