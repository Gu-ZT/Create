package net.createmod.catnip.config.ui;

import java.util.HashMap;
import java.util.Map;
import java.util.function.UnaryOperator;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

public class BaseConfigScreen extends ConfigScreen {
	private static final Map<String, UnaryOperator<BaseConfigScreen>> defaultActions = new HashMap<>();

	protected final String modID;
	@Nullable
	protected ModConfigSpec clientSpec;
	@Nullable
	protected ModConfigSpec commonSpec;
	@Nullable
	protected ModConfigSpec serverSpec;
	protected String clientTitle = "Client Settings";
	protected String commonTitle = "Common Settings";
	protected String serverTitle = "Server Settings";

	public BaseConfigScreen(@Nullable Screen parent, String modID) {
		super(parent);
		this.modID = modID;
		UnaryOperator<BaseConfigScreen> action = defaultActions.get(modID);
		if (action != null) {
			action.apply(this);
		}
	}

	public static void setDefaultActionFor(String modID, UnaryOperator<BaseConfigScreen> transform) {
		defaultActions.put(modID, transform);
	}

	public BaseConfigScreen withSpecs(
		@Nullable ModConfigSpec client,
		@Nullable ModConfigSpec common,
		@Nullable ModConfigSpec server
	) {
		this.clientSpec = client;
		this.commonSpec = common;
		this.serverSpec = server;
		return this;
	}

	public BaseConfigScreen withButtonLabels(String client, String common, String server) {
		this.clientTitle = client;
		this.commonTitle = common;
		this.serverTitle = server;
		return this;
	}

	public BaseConfigScreen withTitles(String client, String common, String server) {
		return withButtonLabels(client, common, server);
	}

	@Override
	protected void init() {
		super.init();
		addRenderableWidget(
			Button.builder(CommonComponents.GUI_DONE, b -> onClose())
				.bounds(width / 2 - 100, height / 2 + 20, 200, 20)
				.build()
		);
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		graphics.centeredText(font, Component.literal(modID + " Configuration"), width / 2, height / 2 - 20, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		if (minecraft != null) {
			minecraft.gui.setScreen(parent);
		}
	}
}
