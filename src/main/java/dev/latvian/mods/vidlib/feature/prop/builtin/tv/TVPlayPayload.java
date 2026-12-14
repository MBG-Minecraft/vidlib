package dev.latvian.mods.vidlib.feature.prop.builtin.tv;

import com.mojang.datafixers.util.Either;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.vidlib.feature.auto.AutoPacket;
import dev.latvian.mods.vidlib.feature.net.Context;
import dev.latvian.mods.vidlib.feature.net.SimplePayload;
import dev.latvian.mods.vidlib.feature.net.SimplePayloadType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.fml.loading.FMLPaths;
import org.intellij.lang.annotations.MagicConstant;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.net.URI;

public record TVPlayPayload(Either<String, String> path, int flags) implements SimplePayload {
	@Target(ElementType.PARAMETER)
	@Retention(RetentionPolicy.CLASS)
	@MagicConstant(flagsFromClass = TVPlayPayload.class)
	public @interface Usage {
	}

	public static final int START_PAUSED = 1;
	public static final int LOOPING = 2;
	public static final int MUTED = 4;
	public static final int NEAREST = 8;

	public static @MagicConstant(flagsFromClass = TVPlayPayload.class) int flags(String flagString) {
		int flags = 0;

		for (var flag : flagString.split("\\+")) {
			switch (flag) {
				case "start_paused" -> flags |= START_PAUSED;
				case "looping" -> flags |= LOOPING;
				case "muted" -> flags |= MUTED;
				case "nearest" -> flags |= NEAREST;
			}
		}

		return flags;
	}

	public static TVPlayPayload uri(String uri, @Usage int flags) {
		return new TVPlayPayload(Either.left(uri), flags);
	}

	public static TVPlayPayload file(String file, @Usage int flags) {
		return new TVPlayPayload(Either.right(file), flags);
	}

	@AutoPacket
	public static final SimplePayloadType<TVPlayPayload> TYPE = SimplePayloadType.vidlib("tv/play", CompositeStreamCodec.of(
		ByteBufCodecs.either(ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8), TVPlayPayload::path,
		ByteBufCodecs.VAR_INT, TVPlayPayload::flags,
		TVPlayPayload::new
	));

	@Override
	public SimplePayloadType<?> getType() {
		return TYPE;
	}

	@Override
	public void handle(Context ctx) {
		play();
	}

	private void play() {
		TVPlayer.start(
			path.map(URI::create, file -> FMLPaths.GAMEDIR.get().resolve(file).toUri()),
			(flags & START_PAUSED) != 0,
			(flags & LOOPING) != 0,
			(flags & MUTED) != 0,
			(flags & NEAREST) != 0
		);
	}
}
