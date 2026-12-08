package dev.latvian.mods.vidlib.feature.plumbob;

import dev.latvian.mods.klib.icon.ItemIcon;
import dev.latvian.mods.vidlib.feature.auto.AutoRegister;
import dev.latvian.mods.vidlib.feature.auto.ServerCommandHolder;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

public interface PlumbobCommand {
	@AutoRegister
	ServerCommandHolder COMMAND = new ServerCommandHolder("plumbob", (command, buildContext) -> command
		.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
		.then(Commands.literal("set")
			.then(Commands.argument("player", EntityArgument.players())
				.then(Commands.argument("data", Plumbob.DATA_TYPE.argument(buildContext))
					.executes(ctx -> plumbob(EntityArgument.getPlayers(ctx, "player"), Plumbob.DATA_TYPE.get(ctx, "data")))
				)
			)
		)
		.then(Commands.literal("item")
			.then(Commands.argument("player", EntityArgument.players())
				.then(Commands.argument("item", ItemArgument.item(buildContext))
					.executes(ctx -> plumbob(EntityArgument.getPlayers(ctx, "player"), new Plumbob(new ItemIcon(ItemArgument.getItem(ctx, "item").createItemStack(1)).ref())))
				)
			)
		)
		.then(Commands.literal("remove")
			.then(Commands.argument("player", EntityArgument.players())
				.executes(ctx -> plumbob(EntityArgument.getPlayers(ctx, "player"), null))
			)
		)
	);

	private static int plumbob(Collection<ServerPlayer> players, @Nullable Plumbob plumbob) {
		for (var player : players) {
			PlayerSessionData.of(player).setPlumbob(plumbob);
		}

		return 1;
	}
}
