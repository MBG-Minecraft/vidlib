package dev.latvian.mods.vidlib.core.api.client;

import dev.latvian.mods.klib.core.NoMixinException;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;

public interface VLClientPacketListener {
	default CommonSessionData vl$getCommonData() {
		throw new NoMixinException(this);
	}
}
