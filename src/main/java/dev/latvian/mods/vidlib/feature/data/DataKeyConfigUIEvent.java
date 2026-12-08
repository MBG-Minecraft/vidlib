package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.vidlib.feature.imgui.ImGraphics;
import dev.latvian.mods.vidlib.feature.imgui.ImGuiEvent;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import dev.latvian.mods.vidlib.feature.session.LevelSessionData;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;

public abstract class DataKeyConfigUIEvent<K> extends ImGuiEvent {
	public static class Server extends DataKeyConfigUIEvent<CommonSessionData> {
		public Server(ImGraphics graphics) {
			super(graphics);
		}
	}

	public static class Level extends DataKeyConfigUIEvent<LevelSessionData<?>> {
		public Level(ImGraphics graphics) {
			super(graphics);
		}
	}

	public static class Player extends DataKeyConfigUIEvent<PlayerSessionData> {
		public Player(ImGraphics graphics) {
			super(graphics);
		}
	}

	public DataKeyConfigUIEvent(ImGraphics graphics) {
		super(graphics);
	}

	public boolean pushGroup(String name) {
		return true;
	}

	public void popGroup() {
	}
}
