package dev.latvian.mods.vidlib.feature.auto;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.Permissions;

import java.util.function.Predicate;

public record ClientCommandHolder(String name, Callback callback) {
	public interface Callback {
		void register(LiteralArgumentBuilder<CommandSourceStack> command, CommandBuildContext buildContext);
	}

	public ClientCommandHolder(String name, ServerCommandHolder holder) {
		this(name, (command, context) -> {
			holder.callback().register(command, context);
			command.requires(isClientSingleplayer());
		});
	}

	public static Predicate<CommandSourceStack> isClientSingleplayer() {
		return source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}
}
