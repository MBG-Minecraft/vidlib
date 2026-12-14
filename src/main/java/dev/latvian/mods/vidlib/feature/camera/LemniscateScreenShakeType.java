package dev.latvian.mods.vidlib.feature.camera;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.registry.DynamicType;
import dev.latvian.mods.klib.registry.UnitType;
import net.minecraft.network.codec.ByteBufCodecs;
import org.joml.Vector2d;
import org.joml.Vector2dc;

public record LemniscateScreenShakeType(float xScale, float yScale) implements ScreenShakeType {
	public static final UnitType<ScreenShakeType> DEFAULT = UnitType.create("default_lemniscate", new LemniscateScreenShakeType(0.6F, 1F));
	public static final UnitType<ScreenShakeType> HORIZONTAL = UnitType.create("horizontal", new LemniscateScreenShakeType(1F, 0F));
	public static final UnitType<ScreenShakeType> VERTICAL = UnitType.create("vertical", new LemniscateScreenShakeType(0F, 1F));

	public static final DynamicType<ScreenShakeType> TYPE = DynamicType.create(
		"lemniscate",
		RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.FLOAT.optionalFieldOf("x_scale", 1F).forGetter(LemniscateScreenShakeType::xScale),
			Codec.FLOAT.optionalFieldOf("y_scale", 1F).forGetter(LemniscateScreenShakeType::yScale)
		).apply(instance, LemniscateScreenShakeType::new)),
		CompositeStreamCodec.of(
			ByteBufCodecs.FLOAT, LemniscateScreenShakeType::xScale,
			ByteBufCodecs.FLOAT, LemniscateScreenShakeType::yScale,
			LemniscateScreenShakeType::new
		)
	);

	@Override
	public DynamicType<ScreenShakeType> type() {
		return TYPE;
	}

	@Override
	public Vector2dc get(float progress) {
		return new Vector2d(Math.cos(progress) * xScale, Math.sin(progress * 2D) * yScale);
	}
}
