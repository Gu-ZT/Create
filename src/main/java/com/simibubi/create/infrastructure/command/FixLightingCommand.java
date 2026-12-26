package com.simibubi.create.infrastructure.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class FixLightingCommand {
	static ArgumentBuilder<CommandSourceStack, ?> register() {
		return Commands.literal("fixLighting")
			.executes(ctx -> {
				Minecraft.getInstance().levelRenderer.clearVisibleSections();

				ctx.getSource().sendSuccess(() -> Component.literal("Rebuilt visible chunk sections."), true);
				return Command.SINGLE_SUCCESS;
			});
	}
}
