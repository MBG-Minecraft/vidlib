package dev.latvian.mods.vidlib.feature.prop.builtin.tv;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.opengl.GlStateManager;
import com.mojang.renderpearl.backend.opengl.GlTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.watermedia.api.player.MediaPlayer;

import static org.lwjgl.opengl.GL30.*;

public class TextureWrapper extends AbstractTexture {
	private final MediaPlayer player;
	private int width;
	private int height;
	private int readFbo;
	private int drawFbo;

	public TextureWrapper(MediaPlayer player) {
		this.player = player;
		this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST);
		createTexture(1, 1);
	}

	private void createTexture(int width, int height) {
		this.width = width;
		this.height = height;
		this.texture = RenderSystem.getDevice()
			.createTexture("tv_texture", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING, GpuFormat.RGBA8_UNORM, width, height, 1, 1);
		this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
	}

	private void releaseFramebuffers() {
		if (readFbo != 0) {
			GlStateManager._glDeleteFramebuffers(readFbo);
			readFbo = 0;
		}

		if (drawFbo != 0) {
			GlStateManager._glDeleteFramebuffers(drawFbo);
			drawFbo = 0;
		}
	}

	/**
	 * 26.3 has no way to adopt a foreign GL texture as a {@link GpuTexture} (the old
	 * {@code GlTexture}-with-id constructor is package private), so the video frame is blitted
	 * into a GPU texture we own every frame.
	 */
	private void updateFrame() {
		long glId = player.texture();
		int newWidth = player.width();
		int newHeight = player.height();
		if (glId == MediaPlayer.NO_TEXTURE || newWidth <= 0 || newHeight <= 0) {
			return;
		}
		if (width != newWidth || height != newHeight) {
			releaseTextures();
			createTexture(newWidth, newHeight);
		}

		if (readFbo == 0) {
			readFbo = GlStateManager.glGenFramebuffers();
		}

		if (drawFbo == 0) {
			drawFbo = GlStateManager.glGenFramebuffers();
		}

		int prevReadFbo = glGetInteger(GL_READ_FRAMEBUFFER_BINDING);
		int prevDrawFbo = glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
		GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, readFbo);
		GlStateManager._glFramebufferTexture2D(GL_READ_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, (int) glId, 0);
		GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, drawFbo);
		GlStateManager._glFramebufferTexture2D(GL_DRAW_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, ((GlTexture) texture).glId(), 0);
		GlStateManager._glBlitFrameBuffer(0, 0, width, height, 0, 0, width, height, GL_COLOR_BUFFER_BIT, GL_NEAREST);
		GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, prevReadFbo);
		GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, prevDrawFbo);
	}

	@Override
	public GpuTexture getTexture() {
		updateFrame();
		return super.getTexture();
	}

	@Override
	public GpuTextureView getTextureView() {
		updateFrame();
		return super.getTextureView();
	}

	@Override
	public void close() {
		releaseFramebuffers();
		super.close();
	}
}
