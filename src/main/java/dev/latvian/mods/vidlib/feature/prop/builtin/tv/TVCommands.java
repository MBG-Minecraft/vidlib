package dev.latvian.mods.vidlib.feature.prop.builtin.tv;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.latvian.mods.klib.entity.PlayerTarget;
import dev.latvian.mods.vidlib.feature.auto.AutoRegister;
import dev.latvian.mods.vidlib.feature.auto.ServerCommandHolder;
import dev.latvian.mods.vidlib.feature.net.SimplePayload;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public interface TVCommands {
	@AutoRegister
	ServerCommandHolder COMMAND = new ServerCommandHolder("tv", (command, buildContext) -> command
		.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
		.then(Commands.literal("play")
			.then(Commands.literal("uri")
				.then(Commands.argument("uri", StringArgumentType.greedyString())
					.executes(ctx -> {
						broadcast(ctx, TVPlayPayload.uri(StringArgumentType.getString(ctx, "uri"), 0));
						return 1;
					})
				)
			)
			.then(Commands.literal("file")
				.then(Commands.argument("file", StringArgumentType.greedyString())
					.executes(ctx -> {
						broadcast(ctx, TVPlayPayload.file(StringArgumentType.getString(ctx, "file"), 0));
						return 1;
					})
				)
			)
			.then(Commands.literal("looping")
				.then(Commands.literal("uri")
					.then(Commands.argument("uri", StringArgumentType.greedyString())
						.executes(ctx -> {
							broadcast(ctx, TVPlayPayload.uri(StringArgumentType.getString(ctx, "uri"), TVPlayPayload.LOOPING));
							return 1;
						})
					)
				)
				.then(Commands.literal("file")
					.then(Commands.argument("file", StringArgumentType.greedyString())
						.executes(ctx -> {
							broadcast(ctx, TVPlayPayload.file(StringArgumentType.getString(ctx, "file"), TVPlayPayload.LOOPING));
							return 1;
						})
					)
				)
			)
			.then(Commands.literal("muted")
				.then(Commands.literal("uri")
					.then(Commands.argument("uri", StringArgumentType.greedyString())
						.executes(ctx -> {
							broadcast(ctx, TVPlayPayload.uri(StringArgumentType.getString(ctx, "uri"), TVPlayPayload.MUTED));
							return 1;
						})
					)
				)
				.then(Commands.literal("file")
					.then(Commands.argument("file", StringArgumentType.greedyString())
						.executes(ctx -> {
							broadcast(ctx, TVPlayPayload.file(StringArgumentType.getString(ctx, "file"), TVPlayPayload.MUTED));
							return 1;
						})
					)
				)
				.then(Commands.literal("looping")
					.then(Commands.literal("uri")
						.then(Commands.argument("uri", StringArgumentType.greedyString())
							.executes(ctx -> {
								broadcast(ctx, TVPlayPayload.uri(StringArgumentType.getString(ctx, "uri"), TVPlayPayload.LOOPING | TVPlayPayload.MUTED));
								return 1;
							})
						)
					)
					.then(Commands.literal("file")
						.then(Commands.argument("file", StringArgumentType.greedyString())
							.executes(ctx -> {
								broadcast(ctx, TVPlayPayload.file(StringArgumentType.getString(ctx, "file"), TVPlayPayload.LOOPING | TVPlayPayload.MUTED));
								return 1;
							})
						)
					)
				)
			)
			.executes(ctx -> {
				broadcast(ctx, new TVControlPayload(TVControlPayload.STOP));
				return 1;
			})
		)
		.then(Commands.literal("pause")
			.executes(ctx -> {
				broadcast(ctx, new TVControlPayload(TVControlPayload.PLAY));
				return 1;
			})
		)
		.then(Commands.literal("stop")
			.executes(ctx -> {
				broadcast(ctx, new TVControlPayload(TVControlPayload.RESET));
				return 1;
			})
		)
	);

	private static void broadcast(CommandContext<CommandSourceStack> ctx, SimplePayload packet) {
		PlayerTarget.of(ctx.getSource().getServer()).s2c(packet);
	}
}
