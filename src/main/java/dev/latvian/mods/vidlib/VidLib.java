package dev.latvian.mods.vidlib;

import dev.latvian.mods.klib.net.KLibNet;
import dev.latvian.mods.klib.registry.CustomRegistryCollector;
import dev.latvian.mods.vidlib.core.VLExtensions;
import dev.latvian.mods.vidlib.feature.atmosphere.VidLibEnvironmentAttributes;
import dev.latvian.mods.vidlib.feature.auto.AutoInit;
import dev.latvian.mods.vidlib.feature.camera.ScreenShakeType;
import dev.latvian.mods.vidlib.feature.cutscene.Cutscene;
import dev.latvian.mods.vidlib.feature.cutscene.step.CutsceneStepType;
import dev.latvian.mods.vidlib.feature.font.TTFFile;
import dev.latvian.mods.vidlib.feature.net.SyncVidLibDataTask;
import dev.latvian.mods.vidlib.feature.particle.VidLibParticles;
import dev.latvian.mods.vidlib.feature.particle.physics.PhysicsParticleData;
import dev.latvian.mods.vidlib.feature.platform.VLPlatformHelper;
import dev.latvian.mods.vidlib.feature.screeneffect.ScreenEffect;
import dev.latvian.mods.vidlib.feature.zone.Zone;
import dev.mrbeastgaming.mods.hub.HubConfig;
import dev.mrbeastgaming.mods.hub.api.HubServerSession;
import dev.mrbeastgaming.mods.hub.api.gateway.HubServerGateway;
import io.netty.util.NettyRuntime;
import io.netty.util.internal.SystemPropertyUtil;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VidLib {
	public static final String ID = "vidlib";
	public static final String NAME = "VidLib";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);
	public static String VERSION = "unknown";

	private static boolean initialized = false;
	private static boolean gameLoaded = false;
	private static MinecraftServer initializedServer = null;

	public static synchronized void init() {
		if (initialized) {
			return;
		}

		initialized = true;

		var implementationVersion = VidLib.class.getPackage().getImplementationVersion();

		if (VERSION.equals("unknown") && implementationVersion != null && !implementationVersion.isEmpty()) {
			VERSION = implementationVersion;
		}

		VidLib.LOGGER.info("VidLib " + VERSION + " loaded");
		Runtime.getRuntime().addShutdownHook(new Thread(HubServerGateway::stopGateway, "Stop-Server-Hub-Gateway"));

		HubConfig.load();
		VidLibEnvironmentAttributes.init();
		VidLibParticles.init();
		KLibNet.registerTask(SyncVidLibDataTask::new);
	}

	public static synchronized void gameLoaded() {
		if (!gameLoaded) {
			gameLoaded = true;
			AutoInit.Type.GAME_LOADED.invoke();
		}
	}

	public static synchronized void initServer(MinecraftServer server) {
		if (initializedServer == server) {
			return;
		}

		LOGGER.info("Netty Threads: " + Math.max(1, SystemPropertyUtil.getInt("io.netty.eventLoopThreads", NettyRuntime.availableProcessors() * 2)));
		initializedServer = server;
		VLExtensions.init();
		init();
		gameLoaded();
		HubServerSession.loadAsync(server);

		if (server.overworld() == null) {
			VLPlatformHelper.INSTANCE.scheduleServerReady(server);
		} else {
			VLPlatformHelper.INSTANCE.onServerReady(server);
		}
	}

	public static void builtInRegistries(CustomRegistryCollector registry) {
		var platform = VLPlatformHelper.INSTANCE;
		registry.register(ScreenShakeType.REGISTRY, platform::collectScreenShakeTypes);
		registry.register(ScreenEffect.REGISTRY, platform::collectScreenEffectTypes);
		registry.register(PhysicsParticleData.REGISTRY);
		registry.register(CutsceneStepType.REGISTRY, platform::collectCutsceneStepTypes);
		registry.register(Cutscene.REGISTRY);
		registry.register(TTFFile.REGISTRY, platform::collectTTFFiles);
		registry.register(Zone.REGISTRY);
	}
}
