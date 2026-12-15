package dev.latvian.mods.vidlib.feature.prop.builtin.tv;

import org.intellij.lang.annotations.MagicConstant;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public interface TVPlayerFlags {
	int START_PAUSED = 1;
	int LOOPING = 2;
	int MUTED = 4;
	int NEAREST = 8;
	int HD = 16;

	@Target({ElementType.PARAMETER, ElementType.METHOD})
	@Retention(RetentionPolicy.CLASS)
	@MagicConstant(flagsFromClass = TVPlayerFlags.class)
	@interface Usage {
	}

	static @Usage int parse(String flagString) {
		int flags = 0;

		for (var flag : flagString.split("\\+")) {
			switch (flag) {
				case "start_paused" -> flags |= START_PAUSED;
				case "looping" -> flags |= LOOPING;
				case "muted" -> flags |= MUTED;
				case "nearest" -> flags |= NEAREST;
				case "hd" -> flags |= HD;
			}
		}

		return flags;
	}
}
