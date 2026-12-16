package dev.latvian.mods.vidlib.feature.prop.builtin.tv;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.latvian.mods.vidlib.feature.auto.AutoRegister;
import dev.latvian.mods.vidlib.feature.auto.ServerCommandHolder;
import dev.latvian.mods.vidlib.feature.session.ServerSessionData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.jspecify.annotations.Nullable;

import java.util.function.UnaryOperator;

public interface TVCommands {
	@AutoRegister
	ServerCommandHolder COMMAND = new ServerCommandHolder("tv", (command, buildContext) -> command
		.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
		.then(Commands.literal("play")
			.then(Commands.argument("media", StringArgumentType.greedyString())
				.executes(ctx -> {
					var media = StringArgumentType.getString(ctx, "media");
					tv(ctx, _ -> TVData.parse(media));
					return 1;
				})
			)
		)
		.then(Commands.literal("stop")
			.executes(ctx -> {
				tv(ctx, _ -> TVData.NONE);
				return 1;
			})
		)
		.then(Commands.literal("pause")
			.executes(ctx -> {
				tv(ctx, tv -> tv.withPaused(true));
				return 1;
			})
		)
		.then(Commands.literal("resume")
			.executes(ctx -> {
				tv(ctx, tv -> tv.withPaused(false));
				return 1;
			})
		)
		.then(Commands.literal("mute")
			.executes(ctx -> {
				tv(ctx, tv -> tv.withMuted(true));
				return 1;
			})
		)
		.then(Commands.literal("unmute")
			.executes(ctx -> {
				tv(ctx, tv -> tv.withMuted(false));
				return 1;
			})
		)
		.then(Commands.literal("refresh")
			.executes(ctx -> {
				tv(ctx, null);
				return 1;
			})
		)
	);

	private static void tv(CommandContext<CommandSourceStack> ctx, @Nullable UnaryOperator<TVData> op) {
		var session = ServerSessionData.of(ctx.getSource().getServer());

		if (op == null) {
			var old = session.getTV();
			session.setTV(TVData.NONE);
			session.schedule(1, () -> session.setTV(old));
		} else {
			session.setTV(op.apply(session.getTV()));
		}
	}
}
