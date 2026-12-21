package dev.latvian.mods.vidlib.integration.replay;

import dev.latvian.mods.klib.KLib;
import dev.latvian.mods.klib.platform.PlatformType;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.replay.api.ReplayMarkerData;
import dev.latvian.mods.replay.api.ReplayMarkerGroup;
import dev.latvian.mods.replay.api.ReplayMarkerType;
import dev.latvian.mods.replay.api.event.RegisterReplaySessionDataEvent;
import dev.latvian.mods.replay.api.event.ReplayCaptureConfigSnapshotEvent;
import dev.latvian.mods.replay.api.event.ReplayCaptureGameSnapshotEvent;
import dev.latvian.mods.replay.api.event.ReplayEntityMenuEvent;
import dev.latvian.mods.replay.api.event.ReplayGetClickTargetEvent;
import dev.latvian.mods.replay.api.event.ReplayHandleClickTargetEvent;
import dev.latvian.mods.replay.api.event.ReplayIconsEvent;
import dev.latvian.mods.replay.api.event.ReplayMenuBarEvent;
import dev.latvian.mods.replay.api.event.ReplayPopupEvent;
import dev.latvian.mods.replay.api.event.ReplayRenderFilterMenuEvent;
import dev.latvian.mods.replay.api.event.ReplaySessionClosedEvent;
import dev.latvian.mods.replay.api.event.ReplaySessionOpenedEvent;
import dev.latvian.mods.replay.api.event.ReplayStyleEvent;
import dev.latvian.mods.replay.api.event.ReplayVisualsMenuEvent;
import dev.latvian.mods.replay.api.event.ReplayWindowsMenuBarEvent;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.client.VidLibClientEventHandler;
import dev.latvian.mods.vidlib.feature.client.VidLibHUD;
import dev.latvian.mods.vidlib.feature.data.DataKey;
import dev.latvian.mods.vidlib.feature.data.DataMapOverrides;
import dev.latvian.mods.vidlib.feature.data.DataMapValue;
import dev.latvian.mods.vidlib.feature.data.InitLevelDataPayload;
import dev.latvian.mods.vidlib.feature.data.InitPlayerDataPayload;
import dev.latvian.mods.vidlib.feature.data.InitServerDataPayload;
import dev.latvian.mods.vidlib.feature.data.SyncLevelDataPayload;
import dev.latvian.mods.vidlib.feature.data.SyncPlayerDataPayload;
import dev.latvian.mods.vidlib.feature.data.SyncServerDataPayload;
import dev.latvian.mods.vidlib.feature.imgui.BuiltInImGui;
import dev.latvian.mods.vidlib.feature.imgui.EntityExplorerPanel;
import dev.latvian.mods.vidlib.feature.imgui.ImGraphics;
import dev.latvian.mods.vidlib.feature.imgui.icon.ImIcons;
import dev.latvian.mods.vidlib.feature.maptextureoverride.MapTextureOverridesReplaySessionData;
import dev.latvian.mods.vidlib.feature.misc.ReplayMarkerPayload;
import dev.latvian.mods.vidlib.feature.note.CreateNotePayload;
import dev.latvian.mods.vidlib.feature.note.DeleteNotePayload;
import dev.latvian.mods.vidlib.feature.note.Note;
import dev.latvian.mods.vidlib.feature.particle.physics.PhysicsParticleManager;
import dev.latvian.mods.vidlib.feature.pin.Pins;
import dev.latvian.mods.vidlib.feature.platform.ClientGameEngine;
import dev.latvian.mods.vidlib.feature.platform.CommonGameEngine;
import dev.latvian.mods.vidlib.feature.prop.AddPropPayload;
import dev.latvian.mods.vidlib.feature.prop.ClientProps;
import dev.latvian.mods.vidlib.feature.prop.PropData;
import dev.latvian.mods.vidlib.feature.prop.PropHitResult;
import dev.latvian.mods.vidlib.feature.prop.PropType;
import dev.latvian.mods.vidlib.feature.prop.PropUI;
import dev.latvian.mods.vidlib.feature.prop.RemovePropsPayload;
import dev.latvian.mods.vidlib.feature.prop.ReplayProp;
import dev.latvian.mods.vidlib.feature.session.ClientSessionData;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import dev.latvian.mods.vidlib.feature.structure.GhostStructure;
import dev.latvian.mods.vidlib.feature.waypoint.ClientWaypoints;
import dev.latvian.mods.vidlib.math.knumber.SyncGlobalNumberVariablesPayload;
import imgui.ImGui;
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

@EventBusSubscriber(modid = VidLib.ID, value = Dist.CLIENT)
public class VLReplayIntegration {
	@Nullable
	private static Object decodeOverrideValue(RegistryAccess registryAccess, DataKey<?, ?> key, @Nullable Object value) {
		try {
			return key.decode(registryAccess, PlatformType.OTHER, value);
		} catch (Exception ex) {
			VidLib.LOGGER.warn("Failed to decode recorded data override for " + key, ex);
			return null;
		}
	}

	private static void addOverrides(RegistryAccess registryAccess, List<? extends DataMapValue<?>> update, BiConsumer<DataKey<?, ?>, Object> setter) {
		for (var u : update) {
			if (u.key() != null) {
				setter.accept(u.key(), decodeOverrideValue(registryAccess, u.key(), u.value()));
			}
		}
	}

	@SubscribeEvent
	public static void replaySessionOpened(ReplaySessionOpenedEvent event) {
		var registryAccess = event.getSession().getRegistryAccess();

		var dataMapOverrideBuilder = new DataMapOverrides.Builder();
		var replayProps = new ArrayList<ReplayProp>();
		var currentReplayProps = new Int2ObjectLinkedOpenHashMap<ReplayProp>();
		var uuidToPlayerInfo = new Object2ObjectOpenHashMap<UUID, NameAndId>();
		var idToPlayerMap = new Int2ObjectLinkedOpenHashMap<NameAndId>();
		var notes = new Object2ObjectLinkedOpenHashMap<UUID, Note>();

		long startTick = event.getSession().getFileInfo().getStartGameTick();

		for (var entry : event.getGamePackets()) {
			if (entry.packet() instanceof ClientboundCustomPayloadPacket c) {
				long now = entry.gameTime();

				switch (c.payload()) {
					case SyncServerDataPayload p -> addOverrides(registryAccess, p.update(), (key, value) -> dataMapOverrideBuilder.setServer(now, Cast.to(key), value));
					case InitServerDataPayload p -> addOverrides(registryAccess, p.update(), (key, value) -> dataMapOverrideBuilder.setServer(now, Cast.to(key), value));
					case SyncLevelDataPayload p -> addOverrides(registryAccess, p.update(), (key, value) -> dataMapOverrideBuilder.setLevel(now, p.dimension(), Cast.to(key), value));
					case InitLevelDataPayload p -> addOverrides(registryAccess, p.update(), (key, value) -> dataMapOverrideBuilder.setLevel(now, p.dimension(), Cast.to(key), value));
					case SyncPlayerDataPayload p -> addOverrides(registryAccess, p.update(), (key, value) -> dataMapOverrideBuilder.setPlayer(now, p.player(), Cast.to(key), value));
					case InitPlayerDataPayload p -> addOverrides(registryAccess, p.update(), (key, value) -> dataMapOverrideBuilder.setPlayer(now, p.player(), Cast.to(key), value));
					// Legacy
					case AddPropPayload p -> {
						var map = new IdentityHashMap<PropData<?, ?>, Object>();
						try {
							p.propType().readReplayUpdate(now, p.id(), registryAccess, p.update(), true, map::put);
						} catch (Exception ex) {
							ex.printStackTrace();
						}

						var old = currentReplayProps.get(p.id());

						if (old != null) {
							old.data.putAll(map);
						} else {
							var rp = new ReplayProp(p.id(), p.propType());
							rp.spawn = p.createdTime();
							rp.data.putAll(map);
							currentReplayProps.put(p.id(), rp);
						}

					}
					case RemovePropsPayload p -> {
						for (var id : p.ids()) {
							var prop = currentReplayProps.remove(id.intValue());

							if (prop != null) {
								prop.remove = now;
								replayProps.add(prop);
							}
						}
					}
					case ReplayMarkerPayload p -> {
						var data = ClientGameEngine.INSTANCE.handleReplayMarker(p.data());

						if (data != null) {
							event.addMarker((int) (now - startTick), ReplayMarkerType.SERVER_RECORDING, data);
						}
					}
					case CreateNotePayload p -> notes.put(p.note().id(), p.note());
					case DeleteNotePayload p -> notes.remove(p.id());
					case null, default -> {
					}
				}
			} else if (entry.packet() instanceof ClientboundPlayerInfoUpdatePacket p) {
				for (var e : p.entries()) {
					if (e.profile() != null) {
						uuidToPlayerInfo.put(e.profileId(), new NameAndId(e.profile()));
					}
				}
			} else if (entry.packet() instanceof ClientboundAddEntityPacket p) {
				if (p.getType() == EntityTypes.PLAYER) {
					var profile = uuidToPlayerInfo.get(p.getUUID());

					if (profile != null) {
						idToPlayerMap.put(p.getId(), profile);

						event.addMarker(entry.replayTime(), ReplayMarkerData.builder()
							.group(ReplayMarkerGroup.PLAYER_ADDED)
							.dimension(entry.dimension())
							.position(new Vec3(p.getX(), p.getY(), p.getZ()))
							.description(profile.name())
							.build()
						);
					}
				}
			} else if (entry.packet() instanceof ClientboundRemoveEntitiesPacket p) {
				for (var id : p.entityIds()) {
					var profile = idToPlayerMap.remove(id.intValue());

					if (profile != null) {
						event.addMarker(entry.replayTime(), ReplayMarkerData.builder()
							.group(ReplayMarkerGroup.PLAYER_REMOVED)
							.dimension(entry.dimension())
							.description(profile.name())
							.build()
						);
					}
				}
			}
		}

		var replayNotes = new ArrayList<>(notes.values());
		Note.REPLAY_NOTES = replayNotes;

		for (var note : replayNotes) {
			event.addMarker((int) (note.timestamp().tick() - startTick), ReplayMarkerType.NOTE, note.toMarkerData());
		}

		long endTick = event.getSession().getFileInfo().getEndGameTick();

		for (var prop : currentReplayProps.values()) {
			prop.remove = endTick;
			replayProps.add(prop);
		}

		replayProps.sort(Comparator.comparingLong(a -> a.spawn));

		VidLib.LOGGER.info("Replay props: " + replayProps.size());

		DataMapOverrides.INSTANCE = dataMapOverrideBuilder.build();
		ReplayProp.LIST = replayProps;
		ReplayProp.MAP = new Int2ObjectOpenHashMap<>();

		for (var prop : replayProps) {
			ReplayProp.MAP.put(prop.id, prop);
		}
	}

	@SubscribeEvent
	public static void replaySessionClosed(ReplaySessionClosedEvent event) {
		DataMapOverrides.INSTANCE = null;
		ReplayProp.MAP = null;
		ReplayProp.LIST = null;
		Note.REPLAY_NOTES = null;
	}

	@SubscribeEvent
	public static void captureConfigSnapshot(ReplayCaptureConfigSnapshotEvent event) {
	}

	@SubscribeEvent
	public static void captureGameSnapshot(ReplayCaptureGameSnapshotEvent event) {
		VidLib.LOGGER.info("Replay Game snapshot");
		var packets = event.getPackets();
		var player = event.getSession().getPlayer();
		var level = player.level();
		var session = ClientSessionData.of(Minecraft.getInstance());
		var registryAccess = player.registryAccess();
		var platformType = session.serverPlatformType;

		packets.s2c(new ReplayMarkerPayload(ReplayMarkerData.builder().group(ReplayMarkerGroup.DATA_SYNC).build()));
		KLib.sync(player, packets, true);
		CommonGameEngine.INSTANCE.collectLevelInfo(level, packets, false, true);
		packets.s2c(new SyncGlobalNumberVariablesPayload(session.globalVariables));
		session.syncData(registryAccess, platformType, packets, session.localPlayer);

		if (!session.markers.isEmpty()) {
			for (var data : session.markers) {
				packets.s2c(new ReplayMarkerPayload(data));
			}
		}
	}

	@SubscribeEvent
	public static void menuBar(ReplayMenuBarEvent event) {
		BuiltInImGui.MAIN_MENU_BAR.buildMenuBar(event.getGraphics(), false);
		ImGui.separator();
	}

	@SubscribeEvent
	public static void windowsBar(ReplayWindowsMenuBarEvent event) {
		event.getItems().add(Pins.MENU_ITEM.enabled(event.getGraphics().isAdmin));
	}

	@SubscribeEvent
	public static void entityMenu(ReplayEntityMenuEvent event) {
		var mc = event.getGraphics().mc;
		EntityExplorerPanel.imgui(event.getGraphics(), event.getEntity(), mc.getDeltaTracker().getGameTimeDeltaPartialTick(event.getEntity() == mc.player));
	}

	@SubscribeEvent
	public static void visualsMenu(ReplayVisualsMenuEvent event) {
		if (event.beginSection("vidlib", "")) {
			if (event.beginSection("flags", "VidLib")) {
				ImGui.checkbox("Show Status Bar###show-bottom-info-bar", BuiltInImGui.SHOW_BOTTOM_INFO_BAR);
				ImGui.checkbox("Props###props", ClientProps.VISIBLE);
				ImGui.checkbox("Physics Particles###physics-particles", PhysicsParticleManager.VISIBLE);
				ImGui.checkbox("Ghost Structures###ghost-structures", GhostStructure.VISIBLE_CONFIG);
				ImGui.sliderFloat("Name Scale###name-scale", VidLibHUD.NAME_SCALE.getData(), 0F, 4F);
				event.endSection();
			}

			if (event.beginSection("waypoints", "Waypoints")) {
				ClientWaypoints.fbVisualsMenu(event.getGraphics());
				event.endSection();
			}

			event.endSection();
		}
	}

	@SubscribeEvent
	public static void renderFilterMenu(ReplayRenderFilterMenuEvent event) {
		if (event.beginSection("props", "Props")) {
			if (ImGui.beginListBox("###props")) {
				for (var propType : PropType.SORTED.get()) {
					boolean visible = !ClientProps.HIDDEN_PROP_TYPES.contains(propType);

					if (ImGui.selectable((visible ? ImIcons.VISIBLE : ImIcons.INVISIBLE) + " " + propType.id(), visible)) {
						if (visible) {
							ClientProps.HIDDEN_PROP_TYPES.add(propType);
						} else {
							ClientProps.HIDDEN_PROP_TYPES.remove(propType);
						}
					}
				}

				ImGui.endListBox();
			}

			event.endSection();
		}
	}

	@SubscribeEvent
	public static void registerReplaySessionData(RegisterReplaySessionDataEvent event) {
		event.register(new PinReplaySessionData());
		event.register(new SelectedPropReplaySessionData());
		event.register(new MapTextureOverridesReplaySessionData());
	}

	@SubscribeEvent
	public static void clickTarget(ReplayGetClickTargetEvent event) {
		var mc = Minecraft.getInstance();
		var ctx = new ClipContext(event.getFrom(), event.getTo(), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player);
		var props = LevelSessionData.of(mc.level).props;
		event.setHitResult(props.clip(ctx, true));
	}

	@SubscribeEvent
	public static void handleClickTarget(ReplayHandleClickTargetEvent event) {
		var mc = Minecraft.getInstance();

		if (mc.level != null && event.getHitResult() instanceof PropHitResult propResult) {
			var data = event.getSession().getData(SelectedPropReplaySessionData.TYPE);
			data.selectedProp = propResult.prop.id;
			data.selectedPropData = propResult.prop.encode(propResult.prop.props.levelData.commonData.nbtOps);
			data.openSelectedPropPopup = true;
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public static void popups(ReplayPopupEvent event) {
		var mc = Minecraft.getInstance();
		var session = ClientSessionData.of(mc);

		if (VidLibClientEventHandler.clientLoaded && mc.level != null && session.isReplay) {
			BuiltInImGui.handle(event.getGraphics());
		}

		var data = event.getSession().getData(SelectedPropReplaySessionData.TYPE);

		if (data.openSelectedPropPopup) {
			ImGui.openPopup("###vidlib-prop-popup");
			data.openSelectedPropPopup = false;
		}

		if (data.selectedProp != 0) {
			ImGui.setNextWindowSizeConstraints(200F, 100F, 800F, Float.MAX_VALUE);
		}

		if (data.selectedProp != 0 && ImGui.beginPopup("###vidlib-prop-popup")) {
			var props = LevelSessionData.of(mc.level).props;
			var propList = props.levelProps;
			var prop = propList == null ? null : propList.get(data.selectedProp);

			if (prop != null) {
				ClientProps.OPEN_PROPS.add(prop.id);
				ImGui.text(prop.toString());
				PropUI.of(prop).imgui(event.getGraphics(), mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
			}

			ImGui.endPopup();
		}

		if (!ImGui.isPopupOpen("###vidlib-prop-popup")) {
			var props = LevelSessionData.of(mc.level).props;
			var propList = props.levelProps;
			var prop = propList == null ? null : propList.get(data.selectedProp);

			if (prop != null) {
				var dataNbt = prop.encode(event.getGraphics().nbtOps);

				if (!data.selectedPropData.equals(dataNbt)) {
					data.makePropKeyframes.add(prop);
				}
			}

			data.selectedProp = 0;
		}
	}

	@SubscribeEvent
	public static void icons(ReplayIconsEvent event) {
		for (var icon : ImIcons.VALUES) {
			if (icon.icon != 0) {
				event.add(icon.icon);
			}
		}

		for (var c : ImIcons.EXTRA_ICONS.get()) {
			event.add(c.toChar());
		}
	}

	@SubscribeEvent
	public static void style(ReplayStyleEvent event) {
		ImGraphics.setFullDefaultStyle(event.getStyle());
	}
}
