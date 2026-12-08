package dev.latvian.mods.vidlib.feature.prop;

import org.joml.Vector3dc;
import org.jspecify.annotations.Nullable;

public interface PropInterpolationData {
	@Nullable
	Number value(PropData<?, ?> key);

	@Nullable
	Vector3dc position(PropData<?, ?> key);

	@Nullable
	Number degrees(PropData<?, ?> key);
}
