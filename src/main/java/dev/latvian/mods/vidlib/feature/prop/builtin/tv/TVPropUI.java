package dev.latvian.mods.vidlib.feature.prop.builtin.tv;

import dev.latvian.mods.vidlib.feature.auto.ClientAutoRegister;
import dev.latvian.mods.vidlib.feature.imgui.ImGraphics;
import dev.latvian.mods.vidlib.feature.prop.PropUI;
import imgui.ImGui;
import imgui.ImVec2;

public class TVPropUI extends PropUI<TVProp> {
	@ClientAutoRegister
	public static final Factory<TVProp> FACTORY = new Factory<>(TVProp.TYPE, TVPropUI::new);

	public TVPropUI(TVProp prop) {
		super(prop);
	}

	@Override
	public void imgui(ImGraphics graphics, float delta) {
		super.imgui(graphics, delta);

		var player = TVPlayer.player;

		float width = Math.min(800F, ImGui.getContentRegionAvailX() - 10F);

		if (player == null) {
			ImGui.text("No Video");
			ImGui.text("? x ?");
			ImGui.image(0L, width, width * 72F / 128F);
			return;
		}

		ImGui.text(player.mrl().uri().toString());
		ImGui.text(player.width() + " x " + player.height());
		ImGui.image(player.texture(), new ImVec2(width, width * player.height() / (float) player.width()));
	}
}
