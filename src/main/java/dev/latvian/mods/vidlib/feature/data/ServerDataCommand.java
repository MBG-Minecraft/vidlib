package dev.latvian.mods.vidlib.feature.data;

import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.vidlib.feature.auto.AutoRegister;
import dev.latvian.mods.vidlib.feature.auto.ServerCommandHolder;
import dev.latvian.mods.vidlib.feature.session.ServerSessionData;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;

public interface ServerDataCommand {
	@AutoRegister
	ServerCommandHolder COMMAND = new ServerCommandHolder("server-data", (command, buildContext) -> {
		command.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));

		for (var key : DataKey.SERVER.all.values()) {
			var cmd = Commands.literal(key.id());

			cmd.then(Commands.literal("get")
				.executes(ctx -> {
					ctx.getSource().sendSuccess(() -> {
						var vl = ServerSessionData.of(ctx.getSource().getServer());
						var value = vl.dataMap.get(key);

						if (value == null) {
							return Component.literal("Server: ").append(Component.literal("null").withColor(TextColor.RED));
						} else {
							var nbt = key.codec().encodeStart(vl.nbtOps, Cast.to(value)).getOrThrow();
							return Component.literal("Server: ").append(NbtUtils.toPrettyComponent(nbt));
						}
					}, false);
					return 1;
				})
			);

			if (key.hasCommand()) {
				cmd.then(Commands.literal("set")
					.then(Commands.argument("value", key.argument(buildContext))
						.executes(ctx -> {
							var vl = ServerSessionData.of(ctx.getSource().getServer());
							var value = key.get(ctx, "value");
							vl.dataMap.set(key, Cast.to(value));
							return 1;
						})
					)
				);

				cmd.then(Commands.literal("reset").executes(ctx -> {
					ServerSessionData.of(ctx.getSource().getServer()).dataMap.reset(key);
					return 1;
				}));
			}

			command.then(cmd);
		}
	});
}
