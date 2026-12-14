package dev.latvian.mods.vidlib.feature.cutscene.step;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class CutsceneStepTypeRegistryEvent extends CustomRegistryTypeEvent<CutsceneStepType> {
	public CutsceneStepTypeRegistryEvent(CustomRegistryTypeCollector<CutsceneStepType> registry) {
		super(registry);
	}
}
