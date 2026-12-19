package dev.latvian.mods.vidlib.core.api.client;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.latvian.mods.klib.core.NoMixinException;
import dev.latvian.mods.klib.texture.SpriteKey;
import dev.latvian.mods.klib.texture.UV;
import dev.latvian.mods.klib.util.Side;
import dev.latvian.mods.vidlib.feature.data.DataKey;
import dev.latvian.mods.vidlib.feature.data.DataMapValue;
import dev.latvian.mods.vidlib.feature.data.TrackedDataMapValue;
import dev.latvian.mods.vidlib.feature.data.UpdateLevelDataValuePayload;
import dev.latvian.mods.vidlib.feature.data.UpdatePlayerDataValuePayload;
import dev.latvian.mods.vidlib.feature.data.UpdateServerDataValuePayload;
import dev.latvian.mods.vidlib.feature.misc.MainMenuOpenedEvent;
import dev.latvian.mods.vidlib.feature.session.ClientSessionData;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;

@SuppressWarnings("resource")
public interface VLMinecraftClient {
	Cache<String, SystemToast.SystemToastId> SYSTEM_TOAST_IDS = CacheBuilder.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).build();

	default Minecraft vl$self() {
		return (Minecraft) this;
	}

	default ClientSessionData vl$getCommonData() {
		throw new NoMixinException(this);
	}

	default void vl$setCommonData(@Nullable ClientSessionData data) {
		throw new NoMixinException(this);
	}

	default float linearizeDepth(float depth) {
		float near = 0.05F;
		float far = vl$self().gameRenderer.gameRenderState().levelRenderState.cameraRenderState.depthFar;
		return near * far / (far + depth * (near - far));
	}

	default TextureAtlasSprite getSprite(SpriteKey sprite) {
		return vl$self().getAtlasManager().get(new SpriteId(sprite.atlas(), sprite.sprite()));
	}

	default UV getSpriteUV(SpriteKey sprite) {
		return sprite.isSpecial() ? UV.FULL : getSprite(sprite).uv();
	}

	default <KArg, K, T> void updateDataValue(KArg arg, DataKey<K, T> key, T value, BiFunction<KArg, List<DataMapValue<K>>, CustomPacketPayload> payload) {
		var player = vl$self().player;
		var tracked = new TrackedDataMapValue<>(key, Side.CLIENT);
		tracked.value = value;
		player.c2s(payload.apply(arg, List.of(DataMapValue.create(player.registryAccess(), vl$getCommonData().serverPlatformType, tracked, false))));
	}

	default <T> void updateServerDataValue(DataKey<CommonSessionData, T> key, T value) {
		updateDataValue((Void) null, key, value, UpdateServerDataValuePayload::new);
	}

	default <T> void updateLevelDataValue(ResourceKey<Level> dimension, DataKey<LevelSessionData<?>, T> key, T value) {
		updateDataValue(dimension, key, value, UpdateLevelDataValuePayload::new);
	}

	default <T> void updatePlayerDataValue(UUID player, DataKey<PlayerSessionData, T> key, T value) {
		updateDataValue(player, key, value, UpdatePlayerDataValuePayload::new);
	}

	default <T> void updatePlayerDataValue(DataKey<PlayerSessionData, T> type, T value) {
		updatePlayerDataValue(vl$self().player.getUUID(), type, value);
	}

	default void runClientCommand(String command) {
		vl$self().player.connection.sendCommand(command.startsWith("/") ? command.substring(1) : command);
	}

	default float getEffectScale() {
		return vl$self().getWindow().getGuiScaledHeight() / 1080F;
	}

	default int vl$reloadCount() {
		return 0;
	}

	default void vl$exitToTitle() {
		var mc = vl$self();

		if (mc.level != null) {
			mc.level.disconnect(Component.translatable("menu.savingLevel"));

			if (mc.isLocalServer()) {
				mc.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")), true);
			} else {
				mc.disconnect(new TitleScreen(), false);
			}
		}

		mc.gui.setScreen(new TitleScreen());
		NeoForge.EVENT_BUS.post(new MainMenuOpenedEvent(mc, false));
	}

	default void vl$toast(String uniqueId, long displayTime, Component title, Component description) {
		SystemToast.SystemToastId id;

		if (uniqueId.isEmpty()) {
			id = new SystemToast.SystemToastId(displayTime);
		} else {
			try {
				id = VLMinecraftClient.SYSTEM_TOAST_IDS.get(uniqueId, () -> new SystemToast.SystemToastId(displayTime));
			} catch (Exception e) {
				id = new SystemToast.SystemToastId(displayTime);
			}
		}

		SystemToast.addOrUpdate(vl$self().gui.toastManager(), id, title, description);
	}

	default void vl$toast(Component title, Component description) {
		vl$toast("", 5000L, title, description);
	}
}
