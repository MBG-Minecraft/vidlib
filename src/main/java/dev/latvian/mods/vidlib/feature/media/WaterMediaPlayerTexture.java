package dev.latvian.mods.vidlib.feature.media;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.frontend.FrontendGpuDevice;
import dev.latvian.mods.vidlib.util.client.UpdatingDynamicTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.watermedia.api.player.MediaPlayer;

public class WaterMediaPlayerTexture extends AbstractTexture implements UpdatingDynamicTexture {
	public final MediaPlayer player;
	public final GpuTexture dummyTexture;

	public WaterMediaPlayerTexture(MediaPlayer player, FilterMode filterMode) {
		this.player = player;

		if (RenderSystem.getDevice() instanceof FrontendGpuDevice f && f.backend instanceof VulkanDevice vkDevice) {
			this.dummyTexture = new WaterMediaDummyVKTexture(vkDevice, player);
		} else {
			this.dummyTexture = new WaterMediaDummyGLTexture(player);
		}

		this.texture = RenderSystem.getDevice().createTexture(
			"Uninitialized VidLib WaterMedia Texture",
			GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_COPY_SRC | GpuTexture.USAGE_TEXTURE_BINDING,
			GpuFormat.RGBA8_UNORM,
			4,
			4,
			1,
			1
		);

		this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
		this.sampler = RenderSystem.getSamplerCache().getRepeat(filterMode, false);
	}

	public void update(boolean update) {
		int width = player.width();
		int height = player.height();

		if (width == 0 || height == 0 || player.texture() == 0L) {
			return;
		}

		if (texture == null || width != texture.getWidth(0) || height != texture.getHeight(0)) {
			releaseTextures();

			this.texture = RenderSystem.getDevice().createTexture(
				"VidLib WaterMedia Texture",
				GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_COPY_SRC | GpuTexture.USAGE_TEXTURE_BINDING,
				GpuFormat.RGBA8_UNORM,
				width,
				height,
				1,
				1
			);

			this.textureView = RenderSystem.getDevice().createTextureView(this.texture);

			RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(dummyTexture, texture, 0, 0, 0, 0, 0, width, height);
		} else if (update) {
			RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(dummyTexture, texture, 0, 0, 0, 0, 0, width, height);
		}
	}

	@Override
	public void update() {
		update(true);
	}

	@Override
	public GpuTexture getTexture() {
		update(false);
		return super.getTexture();
	}

	@Override
	public GpuTextureView getTextureView() {
		update(false);
		return super.getTextureView();
	}
}