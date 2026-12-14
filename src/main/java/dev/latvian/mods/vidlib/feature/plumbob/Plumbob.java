package dev.latvian.mods.vidlib.feature.plumbob;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.color.Color;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.icon.Icon;
import dev.latvian.mods.klib.registry.Ref;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Optional;

public record Plumbob(
	Ref<Icon> icon,
	Optional<Color> outlineColor,
	float offset,
	float scale
) {
	public static final Codec<Plumbob> CODEC = RecordCodecBuilder.create(i -> i.group(
		Icon.CODEC.fieldOf("icon").forGetter(Plumbob::icon),
		Color.CODEC.optionalFieldOf("outline_color").forGetter(Plumbob::outlineColor),
		Codec.FLOAT.optionalFieldOf("offset", 0F).forGetter(Plumbob::offset),
		Codec.FLOAT.optionalFieldOf("scale", 1F).forGetter(Plumbob::scale)
	).apply(i, Plumbob::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, Plumbob> STREAM_CODEC = CompositeStreamCodec.of(
		Icon.STREAM_CODEC, Plumbob::icon,
		ByteBufCodecs.optional(Color.STREAM_CODEC), Plumbob::outlineColor,
		KLibStreamCodecs.FLOAT_OR_ZERO, Plumbob::offset,
		KLibStreamCodecs.FLOAT_OR_ONE, Plumbob::scale,
		Plumbob::new
	);

	public static final DataType<Plumbob> DATA_TYPE = DataType.of("plumbob", CODEC, STREAM_CODEC);

	public Plumbob(Ref<Icon> icon) {
		this(icon, Optional.empty(), 0F, 1F);
	}
}
