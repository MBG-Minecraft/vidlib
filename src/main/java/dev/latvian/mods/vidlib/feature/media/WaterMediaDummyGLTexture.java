package dev.latvian.mods.vidlib.feature.media;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.opengl.FrameBufferCache;
import com.mojang.renderpearl.backend.opengl.GlTexture;
import org.watermedia.api.player.MediaPlayer;

public class WaterMediaDummyGLTexture extends GlTexture {
	private static final FrameBufferCache FRAME_BUFFER_CACHE = new FrameBufferCache();

	private final MediaPlayer player;

	public WaterMediaDummyGLTexture(MediaPlayer player) {
		super(
			GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_COPY_SRC | GpuTexture.USAGE_TEXTURE_BINDING,
			"VidLib WaterMedia Dummy GL Texture",
			GpuFormat.RGBA8_UNORM,
			4,
			4,
			1,
			1,
			0,
			FRAME_BUFFER_CACHE
		);

		this.player = player;
	}

	@Override
	public int getWidth(int mipLevel) {
		return player.width() >> mipLevel;
	}

	@Override
	public int getHeight(int mipLevel) {
		return player.height() >> mipLevel;
	}

	@Override
	public int glId() {
		return (int) player.texture();
	}

	@Override
	public void close() {
	}
}
