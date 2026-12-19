package dev.latvian.mods.vidlib.feature.auto;

import dev.latvian.mods.klib.auto.AutoHelper;
import dev.latvian.mods.klib.util.Lazy;
import dev.latvian.mods.vidlib.VidLib;
import dev.latvian.mods.vidlib.feature.prop.PropUI;
import org.jetbrains.annotations.ApiStatus;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * @see EntityRendererHolder
 * @see BlockEntityRendererHolder
 * @see ClientCommandHolder
 * @see PropUI.Factory
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ClientAutoRegister {
	@ApiStatus.Internal
	Lazy<List<ScanData>> SCANNED = Lazy.of(() -> {
		VidLib.LOGGER.info("Scanning @ClientAutoRegister...");
		var list = new ArrayList<ScanData>();

		AutoHelper.load(ClientAutoRegister.class, EnumSet.of(ElementType.FIELD), (source, classLoader, annotation) -> {
			var initializedClass = annotation.initClass(classLoader);
			var value = annotation.getStaticFieldValue(initializedClass);

			if (value != null) {
				VidLib.LOGGER.info("Found @ClientAutoRegister field " + initializedClass.getName() + "." + annotation.memberName());
				list.add(new ScanData(source, value));
			}
		});

		return list;
	});
}
