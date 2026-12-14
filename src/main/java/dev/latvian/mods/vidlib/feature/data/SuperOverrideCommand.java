package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.util.ComponentUtils;
import dev.latvian.mods.vidlib.feature.auto.ClientAutoRegister;
import dev.latvian.mods.vidlib.feature.auto.ClientCommandHolder;
import dev.latvian.mods.vidlib.feature.session.ClientSessionData;
import dev.latvian.mods.vidlib.feature.session.PlayerSessionData;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public interface SuperOverrideCommand {
	@ClientAutoRegister
	ClientCommandHolder COMMAND = new ClientCommandHolder("super-override", (command, buildContext) -> {
		command.requires(ClientCommandHolder.isClientSingleplayer());

		{
			var serverDataCommand = Commands.literal("server-data");

			var set = Commands.literal("set");
			var reset = Commands.literal("reset");

			for (var key : DataKey.SERVER.all.values()) {
				if (!key.hasCommand()) {
					continue;
				}

				set.then(Commands.literal(key.id())
					.then(Commands.argument("value", key.argument(buildContext))
						.executes(ctx -> {
							var session = ClientSessionData.of(Minecraft.getInstance());
							var value = key.get(ctx, "value");
							session.dataMap.setSuperOverride(key, value);
							return 1;
						})
					)
				);

				reset.then(Commands.literal(key.id())
					.executes(ctx -> {
						var session = ClientSessionData.of(Minecraft.getInstance());
						session.dataMap.removeSuperOverride(key);
						return 1;
					})
				);
			}

			serverDataCommand.then(set);
			serverDataCommand.then(reset);
			command.then(serverDataCommand);
		}

		{
			var levelDataCommand = Commands.literal("level-data");

			var set = Commands.argument("dimension", DimensionArgument.dimension());
			var reset = Commands.argument("dimension", DimensionArgument.dimension());

			for (var key : DataKey.LEVEL.all.values()) {
				if (!key.hasCommand()) {
					continue;
				}

				set.suggests(LevelDataCommand.SESSION_NAMES).then(Commands.literal(key.id())
					.then(Commands.argument("value", key.argument(buildContext))
						.executes(ctx -> {
							var session = ClientSessionData.of(Minecraft.getInstance());
							var value = key.get(ctx, "value");
							var dimension = ResourceKey.create(Registries.DIMENSION, ctx.getArgument("dimension", Identifier.class));
							session.getLevel(dimension).dataMap.setSuperOverride(key, value);
							return 1;
						})
					)
				);

				reset.suggests(LevelDataCommand.SESSION_NAMES).then(Commands.literal(key.id())
					.executes(ctx -> {
						var session = ClientSessionData.of(Minecraft.getInstance());
						var dimension = ResourceKey.create(Registries.DIMENSION, ctx.getArgument("dimension", Identifier.class));
						session.getLevel(dimension).dataMap.removeSuperOverride(key);
						return 1;
					})
				);
			}

			levelDataCommand.then(Commands.literal("set").then(set));
			levelDataCommand.then(Commands.literal("reset").then(reset));
			command.then(levelDataCommand);
		}

		{
			var playerDataCommand = Commands.literal("player-data");

			var set = Commands.argument("player", EntityArgument.players());
			var reset = Commands.argument("player", EntityArgument.players());

			for (var key : DataKey.PLAYER.all.values()) {
				if (!key.hasCommand()) {
					continue;
				}

				set.then(Commands.literal(key.id())
					.then(Commands.argument("value", key.argument(buildContext))
						.executes(ctx -> {
							var value = key.get(ctx, "value");
							var selector = EntityArgument.getPlayers(ctx, "player");

							for (var player : selector) {
								var psession = PlayerSessionData.of(player);
								psession.dataMap.setSuperOverride(key, value);
							}

							return 1;
						})
					)
				);

				reset.then(Commands.literal(key.id())
					.executes(ctx -> {
						var selector = EntityArgument.getPlayers(ctx, "player");

						for (var player : selector) {
							var psession = PlayerSessionData.of(player);
							psession.dataMap.removeSuperOverride(key);
						}

						return 1;
					})
				);
			}

			playerDataCommand.then(Commands.literal("set").then(set));
			playerDataCommand.then(Commands.literal("reset").then(reset));
			command.then(playerDataCommand);
		}

		command.then(Commands.literal("time")
			.executes(ctx -> {
				var time = Long.toUnsignedString(Minecraft.getInstance().level.getGameTime());
				ctx.getSource().sendSuccess(() -> Component.literal("Time: " + time).withStyle(ComponentUtils.withClickToCopyToClipboard(Style.EMPTY, time)), false);
				return 1;
			})
		);
	});
}
