package dev.latvian.mods.vidlib.feature.platform;

import dev.latvian.mods.klib.entity.EntityUtils;
import dev.latvian.mods.klib.net.S2CPacketBundleBuilder;
import dev.latvian.mods.klib.net.S2CPacketConsumer;
import dev.latvian.mods.klib.particle.LineParticleOptions;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.PlatformModInfo;
import dev.latvian.mods.klib.util.GameUtils;
import dev.latvian.mods.klib.util.RuntimeDebugger;
import dev.latvian.mods.klib.util.StringUtils;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.feature.entity.PlayerProfiles;
import dev.latvian.mods.vidlib.feature.entity.VLEntityUtils;
import dev.latvian.mods.vidlib.feature.gradient.VLGradients;
import dev.latvian.mods.vidlib.feature.net.Context;
import dev.latvian.mods.vidlib.feature.prop.PropRemoveType;
import dev.latvian.mods.vidlib.feature.prop.RefreshPropsPayload;
import dev.latvian.mods.vidlib.feature.prop.RemoveAllPropsPayload;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
import dev.latvian.mods.vidlib.feature.session.ServerLevelSessionData;
import dev.latvian.mods.vidlib.feature.session.ServerPlayerSessionData;
import dev.latvian.mods.vidlib.feature.session.ServerSessionData;
import dev.latvian.mods.vidlib.math.knumber.SyncGlobalNumberVariablesPayload;
import dev.mrbeastgaming.mods.hub.api.data.HubFileType;
import dev.mrbeastgaming.mods.hub.api.data.HubUsedPort;
import dev.mrbeastgaming.mods.hub.api.gateway.HubServerGateway;
import dev.mrbeastgaming.mods.hub.api.gateway.HubWorldDirectory;
import dev.mrbeastgaming.mods.hub.file.HubFileUploads;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CommonGameEngine {
	public static CommonGameEngine INSTANCE = new CommonGameEngine();

	private static <T> void setRule(GameRules rules, GameRule<T> rule, T value, MinecraftServer server) {
		GameUtils.setGameRule(rules, rule, value, server);
	}

	public boolean privacyMode() {
		return false;
	}

	public void setupServer(MinecraftServer server) {
		var overworldClock = server.overworld().dimensionTypeRegistration().value().defaultClock();
		if (overworldClock.isPresent()) {
			server.clockManager().setTotalTicks(overworldClock.get(), 6000);
		}

		GameUtils.setWeatherParameters(server, 20000000, 20000000, false, false);
		// 26.3 removed MinecraftServer#setFlightAllowed: flight is now a per-player ability
		// (see the mayFly hook in core/mixin/neo/IPlayerExtensionMixin.java).

		if (server.isSingleplayer()) {
			// 26.3 removed PlayerList#setAllowCommandsForAllPlayers: command permission is now
			// derived from MinecraftServer#getProfilePermissions, which already grants the
			// default permission level to every player.
		}

		setupGameRules(server.overworld().getGameRules(), server);
	}

	public void setupGameRules(GameRules rules, MinecraftServer server) {
		setRule(rules, GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0, server);
		// setRule(rules, GameRules.BLOCK_DROPS, false, server);
		setRule(rules, GameRules.COMMAND_BLOCK_OUTPUT, false, server);
		setRule(rules, GameRules.RESPAWN_RADIUS, 0, server);
		setRule(rules, GameRules.PLAYER_MOVEMENT_CHECK, false, server);
		setRule(rules, GameRules.ELYTRA_MOVEMENT_CHECK, false, server);
		setRule(rules, GameRules.SHOW_ADVANCEMENT_MESSAGES, false, server);
		setRule(rules, GameRules.RAIDS, false, server);
		setRule(rules, GameRules.PLAYERS_SLEEPING_PERCENTAGE, 0, server);
		setRule(rules, GameRules.SPAWN_PATROLS, false, server);
		setRule(rules, GameRules.SPAWN_WANDERING_TRADERS, false, server);
		setRule(rules, GameRules.SPAWN_WARDENS, false, server);
		setRule(rules, GameRules.GLOBAL_SOUND_EVENTS, false, server);

		if (privacyMode()) {
			setRule(rules, GameRules.SHOW_DEATH_MESSAGES, false, server);
		}
	}

	public boolean tickCoralBlocks(ScheduledTickAccess instance, BlockPos pos, Block block) {
		return true;
	}

	@Nullable
	public UUID createOfflinePlayerUUID(String name) {
		if (PlatformHelper.INSTANCE.isDevEnv() && !name.startsWith("Player") && !name.startsWith("Dev")) {
			try {
				VidLib.LOGGER.info("Fetching offline UUID for " + name + "...");
				var profile = PlayerProfiles.get(name);

				if (!profile.isError()) {
					VidLib.LOGGER.info("UUID for " + name + " found: " + profile.profile().id());
					return profile.profile().id();
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}

		return null;
	}

	public ItemStack getInfiniteArrows() {
		return ItemStack.EMPTY;
	}

	public boolean getArrowTrail(AbstractArrow arrow) {
		return arrow.getOwner() instanceof Player;
	}

	public int getArrowDespawnTime(AbstractArrow arrow) {
		return 1200;
	}

	public void spawnArrowTrail(AbstractArrow arrow, Vec3 prevPos, Vec3 pos) {
		var delta = prevPos.subtract(pos);

		if (delta.lengthSqr() > 0.0001D) {
			((ServerLevel) arrow.level()).sendParticles(
				new LineParticleOptions(20, VLGradients.TRAIL, VLGradients.TRAIL, 1),
				true,
				true,
				pos.x,
				pos.y,
				pos.z,
				0,
				delta.x,
				delta.y,
				delta.z,
				1D
			);
		}
	}

	public void handlePacket(Context ctx) {
		if (ctx.listener().flow() == PacketFlow.CLIENTBOUND) {
			if (!forwardHandlePacketToClient(ctx)) {
				return;
			}
		}

		ctx.payload().handleAsync(ctx);
	}

	private boolean forwardHandlePacketToClient(Context ctx) {
		return ClientGameEngine.INSTANCE.handleClientPacket(ctx);
	}

	public boolean handleClientModList(Context ctx, Map<String, PlatformModInfo> mods) {
		/*
		if (player.server.isDedicatedServer()) {
			VidLib.LOGGER.info("Player " + player.getScoreboardName() + " logged in with mods:");

			for (var info : modList) {
				VidLib.LOGGER.info(" - " + info.name() + " (" + info.name() + " / " + info.fileName() + "), " + info.version());
			}
		}
		 */

		return true;
	}

	@Nullable
	public VoxelShape overrideBarrierShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext context) {
		if (context instanceof EntityCollisionContext ctx && ctx.getEntity() != null && blockGetter instanceof Level level && LevelSessionData.of(level).getSoftBarriers()) {
			if (ctx.getEntity() instanceof AbstractArrow) {
				return Shapes.empty();
			}

			if (EntityUtils.isCreative(ctx.getEntity())) {
				return Shapes.empty();
			}
		}

		return null;
	}

	public boolean bypassPlantHitbox(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext ctx) {
		return false;
	}

	public boolean isSmallPlantHitbox(BlockGetter blockGetter) {
		return blockGetter instanceof Level level && LevelSessionData.of(level).isSmallPlantHitbox();
	}

	public boolean isLadder(LevelReader level, BlockPos pos, BlockState state, LivingEntity entity) {
		return false;
	}

	public boolean disableIceMelting(Level level, BlockPos pos, BlockState state) {
		return false;
	}

	public boolean disableBlockGravity(Level level, BlockPos pos, BlockState state) {
		return false;
	}

	public int calculateFallDamage(LivingEntity livingEntity, double fallDistance, float damageMultiplier, DamageSource damageSource, int original) {
		if (livingEntity instanceof Player && nonLethalFalling()) {
			int hp = Mth.floor(livingEntity.getHealth());

			if (original >= hp) {
				return hp - 1;
			}
		}

		return original;
	}

	public boolean nonLethalFalling() {
		return false;
	}

	public boolean replaceFoodTick(ServerPlayer player, FoodData foodData) {
		return false;
	}

	public boolean disableJoinMessages() {
		return true;
	}

	public void heal(LivingEntity entity) {
		if (entity.getHealth() < entity.getMaxHealth()) {
			entity.heal(entity.getMaxHealth());
		}

		entity.extinguishFire();

		if (entity instanceof ServerPlayer player) {
			player.getFoodData().setFoodLevel(20);
			player.getFoodData().setSaturation(20F);
		}
	}

	public boolean disableGolems(Level level, BlockPos pos) {
		return false;
	}

	public boolean disableXP(Level level) {
		return false;
	}

	public boolean disableLeafDecay(BlockState state) {
		return false;
	}

	public boolean disablePricklyBerryBushes(Level level, BlockPos pos, BlockState state, Entity entity) {
		return false;
	}

	public float getAmbientLight(float fallback) {
		if (PlatformHelper.INSTANCE.getGameType().isClient()) {
			return ClientGameEngine.INSTANCE.getAmbientLight(fallback);
		}

		return fallback;
	}

	public boolean disablePacketCapture() {
		return true;
	}

	public void livingTick(LivingEntity entity) {
		if (!entity.level().isClientSide() && entity.getHealth() < entity.getMaxHealth()) {
			var regen = getRegenerationTicks(entity);

			if (regen >= 0) {
				if (regen == 0) {
					VLEntityUtils.heal(entity);
				} else if (entity.tickCount % regen == 0) {
					entity.heal(1F);
				}
			}
		}

		if (entity.getGravity() <= 0D) {
			entity.resetFallDistance();
		}

		if (CommonGameEngine.INSTANCE.isSuspended(entity)) {
			entity.setDeltaMovement(Vec3.ZERO);
		}
	}

	public ItemStack itemInventoryTick(ItemStack stack, Entity entity, @Nullable EquipmentSlot slot) {
		return stack;
	}

	public int getRegenerationTicks(LivingEntity entity) {
		return -1;
	}

	public boolean isSuspended(Entity entity) {
		return entity instanceof Player player && PlayerSessionData.of(player).isSuspended();
	}

	public boolean isTrackedByLocatorBar(LivingEntity entity, boolean original) {
		return original;
	}

	public double getGravityModifier(Entity entity) {
		return isSuspended(entity) ? 0D : 1D;
	}

	public float getSpeedModifier(LivingEntity entity) {
		return isSuspended(entity) ? 0F : 1F;
	}

	public float getFlightSpeedModifier(Player player) {
		return PlayerSessionData.of(player).getFlightSpeedMod();
	}

	public boolean allowPVP(Player from, Player to) {
		return !isSuspended(from) && !isSuspended(to);
	}

	public boolean canVoicechatBroadcast(Player player) {
		return PlayerSessionData.of(player).isStaff() || player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	public boolean isInvulnerable(Entity entity) {
		return false;
	}

	public float getAttackDamage(LivingEntity entity, DamageSource source, float original) {
		return isSuspended(entity) ? 0F : original;
	}

	public boolean isUnpushable(LivingEntity entity) {
		return isSuspended(entity);
	}

	public boolean getScaleDamageWithDifficulty(ServerPlayer player) {
		return true;
	}

	public boolean intersectsSolid(CollisionGetter collisionGetter, @Nullable Entity entity, AABB collisionBox) {
		return collisionGetter instanceof Level level && LevelSessionData.of(level).intersectsSolid(entity, collisionBox);
	}

	public void collectShapesIntersecting(CollisionGetter collisionGetter, @Nullable Entity entity, AABB collisionBox, List<VoxelShape> shapes) {
		if (collisionGetter instanceof Level level) {
			LevelSessionData.of(level).collectShapesIntersecting(entity, collisionBox, shapes);
		}
	}

	public FluidState overrideFluidState(Level level, BlockPos pos) {
		var original = level.getFluidState(pos);

		if (original.isEmpty()) {
			var state = LevelSessionData.of(level).getFluidState(pos);

			if (state != null) {
				return state;
			}
		}

		return original;
	}

	public BlockState overrideFluidStateBlock(Level level, BlockPos pos) {
		return overrideFluidState(level, pos).createLegacyBlock();
	}

	public Float overrideFluidHeight(Level level, FluidState state, BlockPos pos, Float original) {
		if (state.getType() instanceof FlowingFluid flowing) {
			var height = LevelSessionData.of(level).getFluidHeight(flowing, pos);

			if (height > 0F) {
				return height;
			}
		}

		return original;
	}

	public BlockHitResult clip(BlockGetter blockGetter, BlockHitResult result, ClipContext ctx) {
		if (blockGetter instanceof Level level) {
			return LevelSessionData.of(level).clip(result, ctx);
		}

		return result;
	}

	public boolean allowEmoteCommand(CommandSourceStack source) {
		return source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	public boolean allowPlayerListCommand(CommandSourceStack source) {
		return !privacyMode() || source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	public boolean allowMsgCommand(CommandSourceStack source) {
		return !privacyMode() || source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	public boolean allowTeamMsgCommand(CommandSourceStack source) {
		return !privacyMode() || source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	public void modifyDroppedItem(LivingEntity entity, ItemEntity item) {
	}

	public boolean disableSleepStatusAnnouncement(ServerLevel level) {
		return privacyMode();
	}

	public void tickPrecipitation(ServerLevel level, BlockPos blockPos, BlockPos motionBlockedPos, BlockPos belowMotionBlockedPos) {
	}

	public AABB getAttackBoundingBox(Mob mob, AABB original) {
		return original;
	}

	public boolean isAngryByDefault(ServerLevel level, NeutralMob mob) {
		return false;
	}

	public boolean getReceiveCommandFeedback(MinecraftServer server, ServerPlayer player) {
		return PlayerSessionData.of(player).isStaff()/* || server.getPlayerList().isOp(player.getGameProfile())*/;
	}

	public String getBackupInfo(MinecraftServer server, Instant now) {
		return StringUtils.FILE_TIMESTAMP_FORMAT.format(now);
	}

	public String getFullBackupInfo(MinecraftServer server, Instant now, String customName) {
		var name = getBackupInfo(server, now);

		if (!customName.isEmpty()) {
			name += "-" + customName.replaceAll("[^\\w-+]", "").replaceAll("-{2,}", "-");
		}

		while (name.startsWith("-")) {
			name = name.substring(1);
		}

		while (name.endsWith("-")) {
			name = name.substring(0, name.length() - 1);
		}

		if (name.isEmpty()) {
			name = StringUtils.FILE_TIMESTAMP_FORMAT.format(now);
		}

		return name;
	}

	public void tickPlayerSync(ServerPlayer player) {
		/*
		var tags = player.entityTags();

		if (vl$prevTags == null || !vl$prevTags.equals(tags)) {
			vl$prevTags = Set.copyOf(tags);
			player.getServer().vl$level().s2c(new SyncPlayerTagsPayload(player.getUUID(), List.copyOf(tags)));
		}
		 */
	}

	public boolean allowFlight(Player player) {
		return PlayerSessionData.of(player).getCanFly();
	}

	@Nullable
	public Component getBelowNameText(Entity entity, @Nullable Component original) {
		return original;
	}

	public String getServerGatewayName(MinecraftServer server) {
		return ChatFormatting.stripFormatting(server.getMotd().replace("\\n", "\n"));
	}

	public String getServerGatewayStatus(MinecraftServer server) {
		return "";
	}

	public void getUsedPorts(MinecraftServer server, List<HubUsedPort> list) {
		if (server.isPublished()) {
			list.add(HubUsedPort.tcp("Game", server.getPort()));
		}

		int port = RuntimeDebugger.getJdwpListenerPort();

		if (port != -1) {
			list.add(HubUsedPort.tcp("JDWP", port));
		}

		if (server instanceof DedicatedServer dedicatedServer) {
			if (dedicatedServer.getProperties().enableRcon) {
				list.add(HubUsedPort.tcp("RCON", dedicatedServer.getProperties().rconPort));
			}

			if (dedicatedServer.getProperties().enableQuery) {
				list.add(HubUsedPort.udp("Query", dedicatedServer.getProperties().queryPort));
			}
		}
	}

	public void getAvailableWorlds(MinecraftServer server, List<HubWorldDirectory> list) {
		try {
			var root = PlatformHelper.INSTANCE.getGameDirectory().toRealPath().toAbsolutePath();
			var path = server.getWorldPath(LevelResource.ROOT).toRealPath();
			list.add(HubWorldDirectory.of(root, server.getWorldData().getLevelName(), path.getFileName().toString(), path));
		} catch (Exception ex) {
			VidLib.LOGGER.error("Failed to list available world", ex);
		}
	}

	public void collectServerUploads(MinecraftServer server, HubFileUploads uploads) {
		if (server.isDedicatedServer()) {
			var gameDir = uploads.getGameDirectory();
			uploads.addDirectory(gameDir.resolve("crash-reports"), "-server.txt", HubFileType.SERVER_CRASH_REPORT);
			uploads.addDirectory(gameDir.resolve("crash-reports"), "-fml.txt", HubFileType.MOD_LOADER_CRASH_REPORT);
		}
	}

	public void tickPlayer(ServerPlayer player, ServerPlayerSessionData session) {
		session.setStaff(player.entityTags().contains("staff") || player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER));
		session.setTalent(player.entityTags().contains("talent"));
		session.setAFK(isAFK(player));
	}

	public boolean isAFK(ServerPlayer player) {
		return player.getLastActionTime() > 0L && Util.getMillis() - player.getLastActionTime() > 60_000L;
	}

	public void collectLevelInfo(Level level, S2CPacketConsumer packets, boolean newLevel, boolean replay) {
		var session = ServerLevelSessionData.of(level);

		if (newLevel) {
			packets.s2c(new RemoveAllPropsPayload(PropRemoveType.REFRESH));
		} else if (replay) {
			packets.s2c(new RemoveAllPropsPayload(PropRemoveType.REPLAY));
		} else {
			packets.s2c(new RefreshPropsPayload(session.props.levelProps.ids()));
		}

		for (var prop : session.props.levelProps) {
			packets.s2c(prop.createAddPacket());
		}
	}

	public void syncServerPlayer(ServerPlayer player, ServerLevel level, int type) {
		var session = PlayerSessionData.of(player);

		if (type == 0) {
			PlayerProfiles.cache(player.getGameProfile());
			session.setOnline(true);
			session.setName(player.getScoreboardName());
			HubServerGateway.playerLoggedIn(player);
		}

		if (type == 1 || type == 2) {
			HubServerGateway.playerChangedDimension(player, level.dimension());
		}

		var packets = new S2CPacketBundleBuilder();
		collectLevelInfo(level, packets, type != 3, false);

		if (type == 0 || type == 3) {
			packets.s2c(new SyncGlobalNumberVariablesPayload(session.commonData.globalVariables));
			session.commonData.syncData(packets, session);
		}

		packets.send(player);
	}

	public void playerRemoved(MinecraftServer server, ServerPlayer player) {
		var session = PlayerSessionData.of(player);
		session.setOnline(false);

		var packetCapture = ServerSessionData.of(server).packetCapture;

		if (packetCapture != null) {
			packetCapture.disconnect(player.getUUID());
		}

		HubServerGateway.playerLoggedOut(player);
	}

	@Nullable
	public Component getNickname(Player player) {
		return PlayerSessionData.of(player).getNickname();
	}
}