package dev.latvian.mods.vidlib.feature.prop.builtin.tv;

import com.mojang.datafixers.util.Either;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.vidlib.feature.auto.AutoPacket;
import dev.latvian.mods.vidlib.feature.net.Context;
import dev.latvian.mods.vidlib.feature.net.SimplePayload;
import dev.latvian.mods.vidlib.feature.net.SimplePayloadType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.fml.loading.FMLPaths;

import java.net.URI;

public record TVPlayPayload(Either<String, String> path, @TVPlayerFlags.Usage int flags) implements SimplePayload {
	public static TVPlayPayload uri(String uri, @TVPlayerFlags.Usage int flags) {
		return new TVPlayPayload(Either.left(uri), flags);
	}

	public static TVPlayPayload file(String file, @TVPlayerFlags.Usage int flags) {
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
		TVPlayer.start(path.map(URI::create, file -> FMLPaths.GAMEDIR.get().resolve(file).toUri()), flags());
	}
}
