package dev.latvian.mods.vidlib.feature.prop.builtin.tv;

import com.mojang.renderpearl.api.textures.FilterMode;
import dev.latvian.mods.klib.util.ID;
import dev.latvian.mods.vidlib.feature.media.WaterMediaPlayerTexture;
import dev.latvian.mods.vidlib.feature.media.WatermediaUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.core.ClientAsset;
import org.watermedia.api.player.MediaPlayer;
import org.watermedia.api.player.PlayerAPI;
import org.watermedia.api.util.MediaQuality;

import java.util.Objects;

public class TVPlayer {
	public static final ClientAsset.ResourceTexture TEXTURE = new ClientAsset.ResourceTexture(ID.vidlib("misc/tv/video"));

	public static TVData currentTV = TVData.NONE;
	public static MediaPlayer player;
	private static long requestId = 0L;

	public static void updateURL(TVData newData) {
		var oldData = currentTV;

		if (!oldData.equals(newData)) {
			currentTV = newData;

			var oldPlayer = player;
			var oldURI = oldPlayer == null ? null : oldPlayer.mrl().uri();
			var newURI = newData.toURI();
			boolean differentURI = !Objects.equals(oldURI, newURI);

			if (differentURI) {
				requestId++;
			}

			var mc = Minecraft.getInstance();

			if (oldPlayer != null) {
				if (!differentURI) {
					oldPlayer.mute(newData.muted());
					oldPlayer.repeat(newData.looping());
					oldPlayer.pause(newData.paused());

					if (oldData.nearestFiltering() != newData.nearestFiltering()) {
						mc.getTextureManager().register(TEXTURE.texturePath(), new WaterMediaPlayerTexture(oldPlayer, newData.nearestFiltering() ? FilterMode.NEAREST : FilterMode.LINEAR));
					}

					return;
				} else if (newURI == null) {
					mc.getTextureManager().release(TEXTURE.texturePath());
					oldPlayer.release();
					player = null;
				}
			}

			if (newURI == null) {
				return;
			}

			var mrl = PlayerAPI.mrl(newURI);

			if (mrl.status().failed()) {
				mrl = mrl.reload();
			}

			long request = requestId;

			mrl.subscribe(resolved -> mc.execute(() -> {
				if (request != requestId) {
					return;
				}

				var newPlayer = resolved.status().loaded() ? WatermediaUtils.createPlayer(resolved, true, true) : null;

				if (newPlayer != null) {
					if (newData.hd()) {
						newPlayer.quality(MediaQuality.HIGHEST);
					}

					newPlayer.mute(newData.muted());
					newPlayer.repeat(newData.looping());

					if (newData.paused()) {
						newPlayer.startPaused();
					} else {
						newPlayer.start();
					}

					mc.getTextureManager().register(TEXTURE.texturePath(), new WaterMediaPlayerTexture(newPlayer, newData.nearestFiltering() ? FilterMode.NEAREST : FilterMode.LINEAR));
					player = newPlayer;
				} else {
					mc.getTextureManager().release(TEXTURE.texturePath());
					player = null;
				}

				if (oldPlayer != null) {
					oldPlayer.release();
				}
			}));
		}
	}

	public static void reset() {
		var p = player;

		if (p != null) {
			p.seek(0L);
		}
	}

	public static boolean hasVideo() {
		var p = player;
		return p != null && !p.stopped() && !p.error() && p.texture() != MediaPlayer.NO_TEXTURE;
	}
}
