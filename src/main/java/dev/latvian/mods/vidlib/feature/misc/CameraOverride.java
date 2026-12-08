package dev.latvian.mods.vidlib.feature.misc;

import dev.latvian.mods.klib.math.Rotation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public interface CameraOverride {
	default float getFOVModifier(float delta) {
		return 1F;
	}

	default boolean renderPlayer() {
		return false;
	}

	default boolean overrideCamera() {
		return true;
	}

	default boolean hideGui() {
		return false;
	}

	default Biome.@Nullable Precipitation getWeatherOverride() {
		return null;
	}

	Vec3 getCameraPosition(float delta);

	Rotation getCameraRotation(float delta, Vec3 cameraPos);
}
