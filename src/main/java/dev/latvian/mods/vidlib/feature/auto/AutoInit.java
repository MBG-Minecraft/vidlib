package dev.latvian.mods.vidlib.feature.auto;

import dev.latvian.mods.klib.auto.AutoHelper;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.util.Empty;
import dev.latvian.mods.klib.util.Lazy;
import dev.latvian.mods.vidlib.VidLib;
import org.jetbrains.annotations.ApiStatus;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.FIELD})
public @interface AutoInit {
	enum Type {
		DEFAULT(false, false), // ()
		GAME_LOADED(false, false), // ()
		CLIENT_LOADED(true, false), // ()
		ASSETS_CLOSED(true, true), // ()
		ASSETS_LOADED(true, false), // (ResourceManager)
		SERVER_STARTED(false, false), // (MinecraftServer)
		DATA_CLOSED(false, true), // ()
		DATA_LOADED(false, false), // ()
		CHUNKS_RELOADED(true, false), // (ClientLevel)
		SHADERS_LOADED(true, false), // (ResourceManager)
		CLIENT_OPTIONS_SAVED(true, false), // (Options)
		SERVER_STRUCTURES_LOADED(false, false), // (StructureStorage)
		CLIENT_STRUCTURES_LOADED(true, false), // (StructureStorage)
		TEXTURES_RELOADED(true, false), // (TextureReloadParams)
		SAVE_GAME(false, true), // ()

		;

		public final boolean clientOnly;
		public final boolean methodOnly;

		Type(boolean clientOnly, boolean methodOnly) {
			this.clientOnly = clientOnly;
			this.methodOnly = methodOnly;
		}

		public void invoke(Object... args) {
			for (var s : SCANNED.get()) {
				if (s.type() == this) {
					try {
						if (s.method().getParameterCount() == 0) {
							s.method().invoke(null);
						} else {
							s.method().invoke(null, args);
						}
					} catch (Exception ex) {
						VidLib.LOGGER.error("Failed to invoke @AutoInit method " + s.method().getDeclaringClass().getName() + "#" + s.method().getName(), ex);
					}
				}
			}
		}

		public void invoke() {
			invoke(Empty.OBJECT_ARRAY);
		}
	}

	Type[] value() default Type.DEFAULT;

	String requiresMod() default "";

	@ApiStatus.Internal
	Lazy<List<AutoMethod>> SCANNED = Lazy.of(() -> {
		var list = new ArrayList<AutoMethod>();
		VidLib.LOGGER.info("Scanning @AutoInit...");

		AutoHelper.load(AutoInit.class, EnumSet.of(ElementType.TYPE, ElementType.METHOD, ElementType.FIELD), (source, classLoader, ad) -> {
			var types = ad.getEnumValues(Type.class, "value", EnumSet.of(Type.DEFAULT));
			var currentSide = PlatformHelper.INSTANCE.getGameType();

			for (var type : types) {
				if (type == Type.DEFAULT) {
					type = Type.GAME_LOADED;
				}

				if (type.clientOnly && !currentSide.isClient()) {
					VidLib.LOGGER.info("Skipped @AutoInit class " + ad.parentClass().getClassName() + " (Client Only)");
					return;
				}

				if (type.methodOnly && ad.targetType() != ElementType.METHOD) {
					VidLib.LOGGER.info("Skipped @AutoInit class " + ad.parentClass().getClassName() + " (Method Only)");
					return;
				}
			}

			var requiresMod = ad.getValue("requiresMod", "");

			if (!requiresMod.isEmpty() && !PlatformHelper.INSTANCE.isModLoaded(requiresMod)) {
				VidLib.LOGGER.info("Skipped @AutoInit class " + ad.parentClass().getClassName() + " (Missing Mod '" + requiresMod + "')");
				return;
			}

			var initializedClass = ad.initClass(classLoader);

			if (ad.targetType() == ElementType.METHOD) {
				var method = ad.getMethod(initializedClass, classLoader);
				VidLib.LOGGER.info("Found @AutoInit method " + initializedClass.getName() + "#" + method.getName());

				for (var type : types) {
					list.add(new AutoMethod(type == Type.DEFAULT ? Type.GAME_LOADED : type, method));
				}
			} else {
				VidLib.LOGGER.info("Found @AutoInit class " + initializedClass.getName());
			}
		});

		return list;
	});
}
