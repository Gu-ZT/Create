package net.createmod.catnip.config.ui;

import java.util.HashMap;
import java.util.Map;

import org.apache.logging.log4j.util.TriConsumer;
import org.jspecify.annotations.Nullable;

import net.createmod.catnip.gui.AbstractSimiScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ConfigScreen extends AbstractSimiScreen {
	public static final Map<String, TriConsumer<Screen, GuiGraphicsExtractor, Float>> backgrounds = new HashMap<>();
	public static BlockState shadowState = Blocks.AIR.defaultBlockState();

	@Nullable
	protected final Screen parent;

	protected ConfigScreen(@Nullable Screen parent) {
		this.parent = parent;
	}
}
