package dev.latvian.mods.vidlib.feature.clothing;

import com.mojang.blaze3d.platform.NativeImage;
import dev.latvian.mods.klib.gradient.Gradient;
import dev.latvian.mods.klib.registry.Ref;
import dev.latvian.mods.klib.util.Lazy;
import dev.latvian.mods.klib.util.SkinTexture;
import dev.latvian.mods.klib.util.client.ImageUtils;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.feature.auto.AutoInit;
import dev.latvian.mods.vidlib.feature.client.PersistentPixelTexture;
import dev.latvian.mods.vidlib.feature.misc.MiscClientUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ClothedPlayerSkinTexture extends PersistentPixelTexture {
	public record ClothedPlayerSkinCache(NativeImage setImage, Map<Identifier, ClothedPlayerSkinTexture> cache) {
	}

	public static final Lazy<NativeImage> MISSING = Lazy.of(() -> {
		var img = new NativeImage(64, 64, true);

		for (int x = 0; x < 64; x++) {
			for (int y = 0; y < 64; y++) {
				if (x < 8 && y < 8) {
					continue;
				}

				img.setPixel(x, y, ((x % 2) == (y % 2)) ? 0xFF000000 : 0xFFFF00FF);
			}
		}

		return img;
	});

	public static final EnumMap<PlayerModelType, Map<Identifier, Optional<ClothingPartImage>>> PART_CACHE = new EnumMap<>(PlayerModelType.class);
	public static final EnumMap<PlayerModelType, Map<Identifier, NativeImage>> SET_CACHE = new EnumMap<>(PlayerModelType.class);
	public static final EnumMap<PlayerModelType, Map<Identifier, ClothedPlayerSkinCache>> CLOTHED_PLAYER_SKIN_CACHE = new EnumMap<>(PlayerModelType.class);

	@AutoInit(AutoInit.Type.TEXTURES_RELOADED)
	public static void reload() {
		MISSING.forget(NativeImage::close);

		for (var map : PART_CACHE.values()) {
			for (var optional : map.values()) {
				optional.ifPresent(ClothingPartImage::close);
			}
		}

		for (var cache : SET_CACHE.values()) {
			cache.values().forEach(NativeImage::close);
		}

		MiscClientUtils.BUILTIN_SKIN_IMAGE_MAP.values().forEach(NativeImage::close);
		MiscClientUtils.BUILTIN_SKIN_IMAGE_MAP.clear();

		for (var skin : SkinTexture.DEFAULT) {
			try (var in = Minecraft.getInstance().getResourceManager().getResourceOrThrow(skin.asset().id()).open()) {
				var img = NativeImage.read(in);

				if (img.getWidth() == img.getHeight() && img.getWidth() >= 4) {
					MiscClientUtils.BUILTIN_SKIN_IMAGE_MAP.put(skin.asset().id(), img);
				}
			} catch (Exception ignore) {
			}
		}

		PART_CACHE.clear();
		SET_CACHE.clear();
		CLOTHED_PLAYER_SKIN_CACHE.clear();
		ClothingPresets.ready = false;
	}

	@Nullable
	public static synchronized NativeImage computePart(Minecraft mc, PlayerModelType model, Identifier asset, Ref<Gradient> gradient) {
		var map = PART_CACHE.computeIfAbsent(model, m -> new Object2ObjectOpenHashMap<>());
		var tex = map.get(asset);

		if (tex == null) {
			try {
				tex = Optional.of(new ClothingPartImage(mc.getResourceManager(), model, asset));
			} catch (Exception ex) {
				VidLib.LOGGER.warn("Failed to create a clothing part image " + asset, ex);
				tex = Optional.empty();
			}

			map.put(asset, tex);
		}

		if (tex.isPresent()) {
			return tex.get().withGradient(gradient);
		}

		return null;
	}

	public static synchronized NativeImage computeSet(Minecraft mc, PlayerModelType model, ClothingSet set) {
		var map = SET_CACHE.computeIfAbsent(model, m -> new Object2ObjectOpenHashMap<>());
		var uniqueId = set.getUniqueId();
		var img = map.get(uniqueId);

		if (img == null) {
			var layers = new ArrayList<NativeImage>(set.parts.size());

			for (var part : set.parts) {
				var partImg = computePart(mc, model, part.texture(), part.colors());

				if (partImg != null) {
					layers.add(partImg);
				} else {
					layers.add(MISSING.get());
				}
			}

			img = ImageUtils.layeredImage(layers, true);
			map.put(uniqueId, img);
		}

		return img;
	}

	public static synchronized ClientAsset.Texture computeClothedPlayerSkin(Minecraft mc, ClientAsset skin, NativeImage skinImage, PlayerModelType model, ClothingSet clothing) {
		var map = CLOTHED_PLAYER_SKIN_CACHE.computeIfAbsent(model, m -> new Object2ObjectOpenHashMap<>());
		var uniqueId = clothing.getUniqueId();
		var cache = map.get(uniqueId);

		if (cache == null) {
			cache = new ClothedPlayerSkinCache(computeSet(mc, model, clothing), new Object2ObjectOpenHashMap<>());
			map.put(uniqueId, cache);
		}

		var tex = cache.cache.get(skin.id());

		if (tex == null) {
			var pixels = ImageUtils.layeredImage(List.of(skinImage, cache.setImage), false);
			var genTex = new ClothedPlayerSkinTexture(new ClientAsset.ResourceTexture(uniqueId.withPath("vidlib/generated/clothed_player/" + skin.id().getPath() + "/" + uniqueId.getPath() + "/" + model.getSerializedName())), pixels);
			mc.execute(() -> mc.getTextureManager().registerAndLoad(genTex.resourceId(), genTex));
			tex = genTex;
			cache.cache.put(skin.id(), tex);
		}

		return tex.asset;
	}

	public static ClientAsset.@Nullable Texture replace(Minecraft mc, ClientAsset skin, PlayerModelType model, PlayerClothing playerClothing) {
		if (ClothingPresets.ready && playerClothing != null && playerClothing != PlayerClothing.NONE) {
			var skinImage = MiscClientUtils.SKIN_IMAGE_MAP.get(skin.id());

			if (skinImage == null) {
				skinImage = MiscClientUtils.BUILTIN_SKIN_IMAGE_MAP.get(skin.id());
			}

			if (skinImage != null) {
				var clothing = playerClothing.resolve();

				if (!clothing.parts.isEmpty()) {
					return computeClothedPlayerSkin(mc, skin, skinImage, model, clothing);
				}
			}
		}

		return null;
	}

	public static ClientAsset.@Nullable Texture replace(Minecraft mc, PlayerSkin playerSkin, PlayerClothing playerClothing) {
		return replace(mc, playerSkin.body(), playerSkin.model(), playerClothing);
	}

	public final ClientAsset.Texture asset;

	public ClothedPlayerSkinTexture(ClientAsset.Texture asset, NativeImage pixels) {
		super(asset.texturePath());
		this.asset = asset;
		this.pixels = pixels;
	}
}
