package dev.latvian.mods.vidlib.client;

import dev.latvian.mods.klib.util.ID;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.feature.atmosphere.SkyboxRenderer;
import dev.latvian.mods.vidlib.feature.atmosphere.SkyboxTextureId;
import dev.latvian.mods.vidlib.feature.data.InternalServerData;
import dev.latvian.mods.vidlib.feature.progressqueue.ProgressQueue;
import dev.latvian.mods.vidlib.feature.prop.builtin.tv.TVPlayer;
import dev.mrbeastgaming.mods.hub.api.HubAPI;
import dev.mrbeastgaming.mods.hub.api.HubClientSession;
import dev.mrbeastgaming.mods.hub.api.gateway.HubClientGateway;
import dev.mrbeastgaming.mods.hub.event.SyncClientFilesHubEvent;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.NeoForge;

public class VidLibClient {
	public static int levelTick = 0;

	private static final Object SYNC_LOCK = new Object();
	private static boolean syncActive = false;
	private static boolean syncPending = false;
	private static boolean syncPendingFirstTime = false;
	private static volatile boolean syncRequestedOnDisconnect = false;

	public static void init() {
		loadHub();
		Runtime.getRuntime().addShutdownHook(new Thread(HubClientGateway::stopGateway, "Stop-Client-Hub-Gateway"));
		SkyboxRenderer.setCustomTextureMapping(new SkyboxTextureId(ID.vidlib("tv")), TVPlayer.TEXTURE.texturePath());
		InternalServerData.TV.addUpdateListener((_, _, value) -> TVPlayer.updateURL(value));
	}

	public static void loadHub() {
		HubAPI.CLIENT_GATEWAY.setValue(HubClientGateway::get);
		HubClientSession.load(Minecraft.getInstance());
	}

	public static void checkFileSyncOnDisconnect() {
		syncRequestedOnDisconnect = true;
		checkFileSync(false);
	}

	public static void onLoggedIn() {
		syncRequestedOnDisconnect = false;
	}

	public static void checkFileSyncOnMainMenu(boolean isFirstTime) {
		boolean requestedOnDisconnect = syncRequestedOnDisconnect;
		syncRequestedOnDisconnect = false;

		if (isFirstTime || !requestedOnDisconnect) {
			checkFileSync(isFirstTime);
		}
	}

	public static void checkFileSync(boolean isFirstTime) {
		synchronized (SYNC_LOCK) {
			if (syncActive) {
				syncPending = true;
				syncPendingFirstTime |= isFirstTime;
				return;
			}

			syncActive = true;
			syncPending = false;
			syncPendingFirstTime = false;
			ProgressQueue.beginBlockingExit();
		}

		scheduleSyncRun(isFirstTime);
	}

	private static void scheduleSyncRun(boolean isFirstTime) {
		try {
			HubAPI.SEQUENTIAL_EXECUTOR.get().execute(() -> runSync(isFirstTime));
		} catch (Throwable ex) {
			VidLib.LOGGER.error("Failed to schedule client file sync", ex);
			finishSyncRun();
		}
	}

	private static void runSync(boolean isFirstTime) {
		try {
			var session = HubClientSession.CURRENT;

			if (session == null) {
				finishSyncRun();
				return;
			}

			session.upload("Client Sync", uploads -> NeoForge.EVENT_BUS.post(new SyncClientFilesHubEvent(uploads, isFirstTime)))
				.whenComplete((unused, throwable) -> {
					if (throwable != null) {
						VidLib.LOGGER.error("Failed to sync client files", throwable);
					}

					finishSyncRun();
				});
		} catch (Throwable ex) {
			VidLib.LOGGER.error("Failed to sync client files", ex);
			finishSyncRun();
		}
	}

	private static void finishSyncRun() {
		boolean nextFirstTime;

		synchronized (SYNC_LOCK) {
			if (!syncPending) {
				syncActive = false;
				syncPendingFirstTime = false;
				ProgressQueue.endBlockingExit();
				return;
			}

			syncPending = false;
			nextFirstTime = syncPendingFirstTime;
			syncPendingFirstTime = false;
		}

		scheduleSyncRun(nextFirstTime);
	}
}
