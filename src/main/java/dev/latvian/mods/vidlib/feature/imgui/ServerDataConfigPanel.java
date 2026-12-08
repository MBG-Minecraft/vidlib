package dev.latvian.mods.vidlib.feature.imgui;

import dev.latvian.mods.vidlib.feature.data.DataKey;
import dev.latvian.mods.vidlib.feature.data.DataKeyStorage;
import dev.latvian.mods.vidlib.feature.data.DataMap;
import dev.latvian.mods.vidlib.feature.session.ClientSessionData;
import dev.latvian.mods.vidlib.feature.session.CommonSessionData;
import net.minecraft.client.Minecraft;

public class ServerDataConfigPanel extends DataMapConfigPanel<CommonSessionData> {
	public static final ServerDataConfigPanel INSTANCE = new ServerDataConfigPanel();

	private ServerDataConfigPanel() {
		super("Server Data");
	}

	@Override
	public DataKeyStorage<CommonSessionData> getDataKeyStorage() {
		return DataKey.SERVER;
	}

	@Override
	public DataMap<CommonSessionData> getDataMap(Minecraft mc) {
		return ClientSessionData.of(mc).dataMap;
	}

	@Override
	public <T> void sendUpdate(Minecraft mc, DataKey<CommonSessionData, T> key, T value) {
		mc.updateServerDataValue(key, value);
	}
}
