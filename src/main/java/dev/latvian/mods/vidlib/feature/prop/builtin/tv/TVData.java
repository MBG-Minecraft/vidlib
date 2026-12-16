package dev.latvian.mods.vidlib.feature.prop.builtin.tv;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.data.DataType;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.fml.loading.FMLPaths;
import org.jspecify.annotations.Nullable;

import java.net.URI;
import java.util.Set;
import java.util.function.Function;

public record TVData(
	String media,
	boolean file,
	boolean paused,
	boolean muted,
	boolean looping,
	boolean nearestFiltering,
	boolean hd
) {
	public static final TVData NONE = new TVData(
		"",
		false,
		false,
		false,
		false,
		false,
		false
	);

	public static final Codec<TVData> DIRECT_CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.STRING.fieldOf("media").forGetter(TVData::media),
		Codec.BOOL.optionalFieldOf("file", false).forGetter(TVData::file),
		Codec.BOOL.optionalFieldOf("paused", false).forGetter(TVData::paused),
		Codec.BOOL.optionalFieldOf("muted", false).forGetter(TVData::muted),
		Codec.BOOL.optionalFieldOf("looping", false).forGetter(TVData::looping),
		Codec.BOOL.optionalFieldOf("nearest_filtering", false).forGetter(TVData::nearestFiltering),
		Codec.BOOL.optionalFieldOf("hd", false).forGetter(TVData::hd)
	).apply(i, TVData::new));

	public static TVData parse(String string) {
		var parts = string.split(" ", 2);
		var flags = parts.length == 2 ? Set.of(parts[0].split("\\+")) : Set.of();
		var media = parts[parts.length == 2 ? 1 : 0];

		return new TVData(
			media,
			media.startsWith("file://") || !media.contains("://"),
			flags.contains("paused"),
			flags.contains("muted"),
			flags.contains("looping"),
			flags.contains("nearest_filtering"),
			flags.contains("hd")
		);
	}

	public static final Codec<TVData> CODEC = Codec.either(Codec.STRING, DIRECT_CODEC).xmap(either -> either.map(TVData::parse, Function.identity()), Either::right);

	public static final StreamCodec<ByteBuf, TVData> STREAM_CODEC = CompositeStreamCodec.of(
		ByteBufCodecs.STRING_UTF8, TVData::media,
		ByteBufCodecs.BOOL, TVData::file,
		ByteBufCodecs.BOOL, TVData::paused,
		ByteBufCodecs.BOOL, TVData::muted,
		ByteBufCodecs.BOOL, TVData::looping,
		ByteBufCodecs.BOOL, TVData::nearestFiltering,
		ByteBufCodecs.BOOL, TVData::hd,
		TVData::new
	);

	public static final DataType<TVData> DATA_TYPE = DataType.of("tv", CODEC, STREAM_CODEC);

	@Nullable
	public URI toURI() {
		if (media.isEmpty()) {
			return null;
		} else if (file) {
			return FMLPaths.GAMEDIR.get().resolve(media).toUri();
		} else {
			return URI.create(media);
		}
	}

	public boolean isNone() {
		return media.isEmpty();
	}

	public TVData withPaused(boolean paused) {
		return isNone() ? NONE : new TVData(media, file, paused, muted, looping, nearestFiltering, hd);
	}

	public TVData withMuted(boolean muted) {
		return isNone() ? NONE : new TVData(media, file, paused, muted, looping, nearestFiltering, hd);
	}
}
