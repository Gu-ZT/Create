package com.simibubi.create.infrastructure.command;

import java.util.Locale;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService;
import com.simibubi.create.foundation.utility.CameraAngleAnimationService.Mode;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.FloatArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

public class CameraAngleCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("angle")
			.requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
			.then(Commands.argument("players", EntityArgument.players())
				.then(Commands.literal("yaw")
					.then(Commands.argument("degrees", FloatArgument.floatArg())
						.executes(ctx -> {
							float angleTarget = FloatArgument.getFloat(ctx, "degrees");
							CameraAngleAnimationService.setYawTarget(angleTarget);

							return Command.SINGLE_SUCCESS;
						})
					)
				).then(Commands.literal("pitch")
					.then(Commands.argument("degrees", FloatArgument.floatArg())
						.executes(ctx -> {
							float angleTarget = FloatArgument.getFloat(ctx, "degrees");
							CameraAngleAnimationService.setPitchTarget(angleTarget);

							return Command.SINGLE_SUCCESS;
						})
					)
				).then(Commands.literal("mode")
					.then(Commands.argument("mode", StringArgument.word())
						.suggests(((ServerOnlyCustomSuggestion) (server, ctx, builder) -> {
							String rem = builder.getRemainingLowerCase();
							for (Mode m : Mode.values()) {
								String name = m.name().toLowerCase(Locale.ROOT);
								if (name.startsWith(rem))
									builder.suggest(name);
							}
							return builder.buildFuture();
						}).toBrigadier())
						.executes(ctx -> {
							Mode mode = Mode.valueOf(StringArgument.getString(ctx, "mode").toUpperCase(Locale.ROOT));

							CameraAngleAnimationService.setAnimationMode(mode);

							return Command.SINGLE_SUCCESS;
						})
						.then(Commands.argument("speed", FloatArgument.floatArg(0))
							.executes(ctx -> {
								Mode mode = Mode.valueOf(StringArgument.getString(ctx, "mode").toUpperCase(Locale.ROOT));
								float speed = FloatArgument.getFloat(ctx, "speed");

								CameraAngleAnimationService.setAnimationMode(mode);
								CameraAngleAnimationService.setAnimationSpeed(speed);

								return Command.SINGLE_SUCCESS;
							})
						))
				)
			);
	}
}
