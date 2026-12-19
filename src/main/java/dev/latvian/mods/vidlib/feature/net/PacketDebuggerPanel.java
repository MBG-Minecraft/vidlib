package dev.latvian.mods.vidlib.feature.net;

import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.vidlib.feature.imgui.ImGraphics;
import dev.latvian.mods.vidlib.feature.imgui.Panel;
import imgui.ImGui;
import imgui.type.ImBoolean;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class PacketDebuggerPanel extends Panel {
	public record LoggedPacket(Instant timestamp, long gameTime, CustomPayload payload) {
	}

	public static final PacketDebuggerPanel INSTANCE = new PacketDebuggerPanel();

	public final List<LoggedPacket> debugPackets;
	public final ImBoolean includeHidden;

	public PacketDebuggerPanel() {
		super("packet-debugger", "Packet Debugger");
		this.debugPackets = new ArrayList<>();
		this.includeHidden = new ImBoolean(false);
	}

	@Override
	public void content(ImGraphics graphics) {
		if (!graphics.inGame) {
			ImGui.text("No packets");
			return;
		}

		ImGui.pushItemWidth(-1F);
		ImGui.checkbox("Include Hidden Packets", includeHidden);

		for (int i = 0; i < debugPackets.size(); i++) {
			var p = debugPackets.get(i);

			if (p.payload.allowDebugLogging() || includeHidden.get()) {
				if (graphics.collapsingHeader(p.payload.getType().type().id() + "###packet-" + i, 0)) {
					ImGui.textWrapped(p.toString());
				}
			}
		}

		ImGui.popItemWidth();
	}
}
