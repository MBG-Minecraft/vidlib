package dev.latvian.mods.vidlib.feature.session;

import dev.latvian.mods.klib.bulk.BlockModificationBuilder;
import dev.latvian.mods.klib.bulk.BulkLevelModification;
import dev.latvian.mods.klib.bulk.BulkLevelModificationBundle;
import dev.latvian.mods.klib.knumber.KNumberContext;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.registry.Ref;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.core.VLExtensions;
import dev.latvian.mods.vidlib.core.api.neoforge.VLTicketTracker;
import dev.latvian.mods.vidlib.feature.prop.ServerProps;
import dev.latvian.mods.vidlib.feature.zone.Anchor;
import dev.latvian.mods.vidlib.feature.zone.AnchorTickets;
import it.unimi.dsi.fastutil.longs.LongArraySet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Util;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.TicketStorage;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;

import java.nio.file.Path;
import java.util.UUID;
import java.util.function.Function;

public class ServerLevelSessionData extends LevelSessionData<ServerProps> {
	private static final Function<ServerLevel, ServerLevelSessionData> FACTORY = level -> ServerSessionData.of(level.getServer()).getLevel(level.dimension());

	public static ServerLevelSessionData of(ServerLevel level) {
		return VLExtensions.compute(level, 522, FACTORY);
	}

	public final ServerSessionData serverData;
	public final MinecraftServer server;
	private final ServerLevel level;

	public ServerLevelSessionData(ServerSessionData serverData, MinecraftServer server, ServerLevel level) {
		super(serverData, level.dimension());
		this.serverData = serverData;
		this.server = server;
		this.level = level;
		this.props = new ServerProps(this, level);
	}

	public ServerLevel getLevel() {
		return level;
	}

	public Path getDataPath() {
		var dimensionPath = dimension.identifier().getNamespace() + "_" + dimension.identifier().getPath();
		return server.getWorldPath(LevelResource.DATA).resolve("vidlib/dimensions/" + dimensionPath.replace('/', '_') + ".nbt");
	}

	public void load() {
		dataMap.load(server, getDataPath());
	}

	public void save() {
		dataMap.save(server, this::getDataPath);
	}

	@Override
	public KNumberContext createGlobalContext() {
		var ctx = new KNumberContext(serverData.globalVariables);
		ctx.updateLevelData(getLevel());
		return ctx;
	}

	@Override
	public void setAnchor(Anchor anchor) {
		super.setAnchor(anchor);

		if (PlatformHelper.INSTANCE.getPlatform() == PlatformType.NEOFORGE) {
			updateLoadedChunks();
		}
	}

	public LongOpenHashSet getChunksToLoad() {
		var toLoad = new LongOpenHashSet();

		for (var zone : zones) {
			if (zone.anchor) {
				zone.volume.intBox().collectChunkPositions(toLoad);
			}
		}

		for (var area : getAnchor().volumes()) {
			area.collectChunkPositions(toLoad);
		}

		return toLoad;
	}

	public void updateLoadedChunks() {
		var level = getLevel();
		var ticketStorage = level.getDataStorage().computeIfAbsent(TicketStorage.TYPE);
		var currentlyLoaded = new LongOpenHashSet();

		for (var entry : ((VLTicketTracker<UUID>) ticketStorage.getEntityForcedChunks()).vl$getTickets().long2ObjectEntrySet()) {
			for (var ticketOwner : entry.getValue()) {
				if (ticketOwner.vl$getId().equals(AnchorTickets.TICKET_CONTROLLER.id())) {
					currentlyLoaded.add(entry.getLongKey());
					break;
				}
			}
		}

		var toLoad = getChunksToLoad();
		int toLoadCount = toLoad.size();
		var toUnload = new LongOpenHashSet(currentlyLoaded);
		toUnload.removeAll(toLoad);
		toLoad.removeAll(currentlyLoaded);

		VidLib.LOGGER.info("Force-loaded " + toLoad.size() + "/" + toLoadCount + " chunks, unloaded " + toUnload.size() + " chunks (previously " + currentlyLoaded.size() + ")");

		for (var pos : toLoad) {
			AnchorTickets.TICKET_CONTROLLER.forceChunk(level, Util.NIL_UUID, ChunkPos.getX(pos), ChunkPos.getZ(pos), true, false);
		}

		for (var pos : toUnload) {
			AnchorTickets.TICKET_CONTROLLER.forceChunk(level, Util.NIL_UUID, ChunkPos.getX(pos), ChunkPos.getZ(pos), false, false);
		}
	}

	public void validateLoadedChunks(TicketHelper ticketHelper) {
		var toLoad = getChunksToLoad();
		int unloaded = 0;
		int total = 0;
		var ticketSet = ticketHelper.getEntityTickets().get(Util.NIL_UUID);

		if (ticketSet != null) {
			var itr = new LongArraySet(ticketSet.normal()).iterator();

			while (itr.hasNext()) {
				var chunk = itr.nextLong();

				if (!toLoad.contains(chunk)) {
					ticketHelper.removeTicket(Util.NIL_UUID, chunk, false);
					unloaded++;
				}

				total++;
			}
		}

		VidLib.LOGGER.info("Unloaded " + unloaded + "/" + total + " expired force-loaded chunks");
	}

	@Override
	public int bulkModify(Level level, boolean undoable, Ref<BulkLevelModification> modification) {
		var optimized = modification.optimizedRef();

		if (modification == BulkLevelModification.NONE) {
			return 0;
		}

		if (optimized.value() instanceof BulkLevelModificationBundle b) {
			var builder = new BlockModificationBuilder();

			for (var m : b.list()) {
				m.value().apply(builder);
			}

			optimized = builder.build();
		}

		return super.bulkModify(level, undoable, optimized);
	}
}
