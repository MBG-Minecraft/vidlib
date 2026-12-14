package dev.latvian.mods.vidlib.feature.misc.command;

import dev.latvian.mods.vidlib.feature.auto.AutoRegister;
import dev.latvian.mods.vidlib.feature.auto.ServerCommandHolder;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

public interface NicknameCommand {
	@AutoRegister
	ServerCommandHolder COMMAND = new ServerCommandHolder("nickname", (command, buildContext) -> command
		.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
		.then(Commands.argument("player", EntityArgument.players())
			.then(Commands.literal("remove")
				.executes(ctx -> nickname(EntityArgument.getOptionalPlayers(ctx, "player"), null))
			)
			.then(Commands.argument("nickname", ComponentArgument.textComponent(buildContext))
				.executes(ctx -> nickname(EntityArgument.getOptionalPlayers(ctx, "player"), ComponentArgument.getResolvedComponent(ctx, "nickname")))
			)
		)
	);

	private static int nickname(Collection<ServerPlayer> players, @Nullable Component name) {
		for (var player : players) {
			PlayerSessionData.of(player).setNickname(name == null ? null : name.copy());
		}

		return 1;
	}
}
