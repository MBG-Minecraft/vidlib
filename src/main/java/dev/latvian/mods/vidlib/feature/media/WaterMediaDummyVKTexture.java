package dev.latvian.mods.vidlib.feature.media;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.backend.vulkan.VulkanDevice;
import com.mojang.renderpearl.backend.vulkan.VulkanGpuTexture;
import org.watermedia.api.player.MediaPlayer;

public class WaterMediaDummyVKTexture extends VulkanGpuTexture {
	private final MediaPlayer player;

	public WaterMediaDummyVKTexture(VulkanDevice vkDevice, MediaPlayer player) {
		super(
			vkDevice,
			GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_COPY_SRC | GpuTexture.USAGE_TEXTURE_BINDING,
			"VidLib WaterMedia Dummy VK Texture",
			GpuFormat.RGBA8_UNORM,
			4,
			4,
			1,
			1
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
	public long vkImage() {
		return player.texture();
	}
}
