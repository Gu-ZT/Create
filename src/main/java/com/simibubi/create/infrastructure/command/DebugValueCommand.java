package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.builder.ArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

public class DebugValueCommand {

	public static float value = 0;

	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("debugValue")
			.requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_OWNER)))
			.then(Commands.argument("value", FloatArgument.floatArg())
				.executes((ctx) -> {
					value = FloatArgument.getFloat(ctx, "value");
					ctx.getSource().sendSuccess(() -> {
						return Component.literal("Set value to: " + value);
					}, true);
					return 1;
				}));

	}
}
