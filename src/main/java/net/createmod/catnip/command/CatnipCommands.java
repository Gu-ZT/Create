package net.createmod.catnip.command;

import java.util.Collections;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;

import net.minecraft.commands.CommandSourceStack;

public class CatnipCommands {
	public static LiteralCommandNode<CommandSourceStack> buildRedirect(
		final String alias,
		final LiteralCommandNode<CommandSourceStack> destination
	) {
		LiteralArgumentBuilder<CommandSourceStack> builder = LiteralArgumentBuilder
			.<CommandSourceStack>literal(alias)
			.requires(destination.getRequirement())
			.forward(destination.getRedirect(), destination.getRedirectModifier(), destination.isFork())
			.executes(destination.getCommand());
		for (CommandNode<CommandSourceStack> child : destination.getChildren()) {
			builder.then(child);
		}
		return builder.build();
	}

	public static void createOrAddToShortcut(
		CommandDispatcher<CommandSourceStack> dispatcher,
		String shortcut,
		LiteralCommandNode<CommandSourceStack> createRoot
	) {
		CommandNode<CommandSourceStack> node = dispatcher.findNode(Collections.singleton(shortcut));
		if (node != null) {
			for (CommandNode<CommandSourceStack> child : createRoot.getChildren()) {
				node.addChild(child);
			}
			return;
		}
		dispatcher.getRoot().addChild(CatnipCommands.buildRedirect(shortcut, createRoot));
	}
}
