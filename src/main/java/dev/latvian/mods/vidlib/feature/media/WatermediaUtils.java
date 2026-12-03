package dev.latvian.mods.vidlib.feature.media;

import dev.latvian.mods.klib.platform.PlatformHelper;
import net.minecraft.client.Minecraft;
import org.bytedeco.ffmpeg.global.avutil;
import org.jetbrains.annotations.Nullable;
import org.watermedia.api.codecs.CodecsAPI;
import org.watermedia.api.player.GFXEngine;
import org.watermedia.api.player.MRL;
import org.watermedia.api.player.MediaPlayer;
import org.watermedia.api.player.PlayerAPI;

public class WatermediaUtils {
	private static volatile boolean logsSuppressed = false;

	@Nullable
	public static MediaPlayer createPlayer(MRL mrl, boolean video, boolean audio) {
		if (!logsSuppressed && PlatformHelper.INSTANCE.isDevEnv() && CodecsAPI.ffmpegLoaded()) {
			avutil.av_log_set_flags(avutil.AV_LOG_PRINT_LEVEL | avutil.AV_LOG_SKIP_REPEATED);
			avutil.av_log_set_level(avutil.AV_LOG_INFO);
			logsSuppressed = true;
		}

		return PlayerAPI.player(mrl, 0, video ? WatermediaUtils::graphicsEngine : () -> null, audio ? PlayerAPI::alEngine : () -> null);
	}

	private static GFXEngine graphicsEngine() {
		var mc = Minecraft.getInstance();
		return PlayerAPI.glEngine(mc.getRunningThread(), mc);
	}
}
