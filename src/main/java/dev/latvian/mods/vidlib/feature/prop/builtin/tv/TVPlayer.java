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

import java.net.URI;

public class TVPlayer {
	public static final ClientAsset.ResourceTexture TEXTURE = new ClientAsset.ResourceTexture(ID.vidlib("prop/tv/video"));

	public static MediaPlayer player;
	private static long requestId;
	private static boolean paused;
	private static boolean muted;

	public static void start(URI uri) {
		start(uri, 0);
	}

	public static void start(URI uri, @TVPlayerFlags.Usage int flags) {
		TVPlayer.paused = (flags & TVPlayerFlags.START_PAUSED) != 0;
		TVPlayer.muted = (flags & TVPlayerFlags.MUTED) != 0;
		boolean looping = (flags & TVPlayerFlags.LOOPING) != 0;
		boolean nearest = (flags & TVPlayerFlags.NEAREST) != 0;
		boolean hd = (flags & TVPlayerFlags.HD) != 0;

		if (player != null && uri.equals(player.mrl().uri())) {
			player.mute(muted);
			player.repeat(looping);

			if (!player.ended() && !player.stopped() && !player.error() && player.seek(0L)) {
				player.pause(paused);
			} else {
				startPlayback();
			}

			return;
		}

		stop();

		long request = requestId;
		var mc = Minecraft.getInstance();
		var mrl = PlayerAPI.mrl(uri);

		if (mrl.status().failed()) {
			mrl = mrl.reload();
		}

		mrl.subscribe(resolved -> mc.execute(() -> {
			if (request != requestId || !resolved.status().loaded()) {
				return;
			}

			player = WatermediaUtils.createPlayer(resolved, true, true);

			if (player != null) {
				if (hd) {
					player.quality(MediaQuality.HIGHEST);
					player.lod(MediaPlayer.LodLevel.MAX);
				}

				var texture = new WaterMediaPlayerTexture(player, nearest ? FilterMode.NEAREST : FilterMode.LINEAR);
				mc.getTextureManager().register(TEXTURE.texturePath(), texture);
				player.mute(TVPlayer.muted);
				player.repeat(looping);
				startPlayback();
			}
		}));
	}

	private static void startPlayback() {
		if (paused) {
			player.startPaused();
		} else {
			player.start();
		}
	}

	public static void play() {
		paused = false;

		if (player != null) {
			player.resume();
		}
	}

	public static void pause() {
		paused = true;

		if (player != null) {
			player.pause();
		}
	}

	public static void stop() {
		requestId++;

		if (player != null) {
			Minecraft.getInstance().getTextureManager().release(TEXTURE.texturePath());
			player.release();
			player = null;
		}
	}

	public static void reset() {
		if (player != null) {
			player.seek(0L);
		}
	}

	public static void mute() {
		muted = true;

		if (player != null) {
			player.mute(true);
		}
	}

	public static void unmute() {
		muted = false;

		if (player != null) {
			player.mute(false);
		}
	}

	public static boolean hasVideo() {
		return player != null && !player.stopped() && !player.error() && player.texture() != MediaPlayer.NO_TEXTURE;
	}
}
