package dev.latvian.mods.vidlib.feature.session;

import dev.latvian.mods.klib.knumber.KNumberContext;
import dev.latvian.mods.klib.util.PauseType;
import dev.latvian.mods.vidlib.core.api.client.VLClientLevel;
import dev.latvian.mods.vidlib.feature.prop.ClientProps;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public class ClientLevelSessionData extends LevelSessionData<ClientProps> {
	public static ClientLevelSessionData of(Level level) {
		return ((VLClientLevel) level).vl$getLevelData();
	}

	public final ClientSessionData clientData;

	public ClientLevelSessionData(ClientSessionData clientData, ResourceKey<Level> dimension) {
		super(clientData, dimension);
		this.clientData = clientData;
	}

	@Override
	public KNumberContext createGlobalContext() {
		var ctx = new KNumberContext(clientData.globalVariables);
		ctx.updateLevelData(clientData.mc.level);
		ctx.entity = clientData.mc.player;
		ctx.delta = clientData.mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		return ctx;
	}

	@Override
	public void tick(Level level, PauseType pauseType) {
		super.tick(level, pauseType);
		((ClientLevel) level).vl$updateAttributes();
	}
}
