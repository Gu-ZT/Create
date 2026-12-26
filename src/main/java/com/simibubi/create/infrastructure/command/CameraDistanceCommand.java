package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.simibubi.create.content.trains.CameraDistanceModifier;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.FloatArgument;

public class CameraDistanceCommand {
	public static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("camera")
			.then(Commands.literal("reset")
				.executes(ctx -> {
					CameraDistanceModifier.zoomOut(1);

					return Command.SINGLE_SUCCESS;
				})
			).then(Commands.argument("multiplier", FloatArgument.floatArg(1))
				.executes(ctx -> {
					float multiplier = FloatArgument.getFloat(ctx, "multiplier");
					CameraDistanceModifier.zoomOut(multiplier);

					return Command.SINGLE_SUCCESS;
				})
			);
	}
}
