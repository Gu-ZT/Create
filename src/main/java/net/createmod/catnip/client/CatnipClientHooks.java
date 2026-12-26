package net.createmod.catnip.client;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.lang.LangNumberFormat;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.placement.PlacementClient;
import net.createmod.catnip.render.StitchedSprite;
import net.createmod.catnip.render.SuperByteBufferCache;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.neoforged.neoforge.client.event.ClientTickEvent;

public final class CatnipClientHooks {
	private CatnipClientHooks() {}

	public static void onClientTickPost(ClientTickEvent.Post event) {
		AnimationTickHolder.tick();
		Outliner.getInstance().tickOutlines();
		PlacementClient.tick();
	}

	public static void onAtlasStitch(TextureAtlas atlas) {
		StitchedSprite.afterAtlasStitch(atlas);
	}

	public static void onResourceReload() {
		SuperByteBufferCache.getInstance().invalidate();
		LangNumberFormat.numberFormat.update();
	}

	public static void onRenderCrosshairOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		PlacementClient.renderCrosshairOverlay(graphics, deltaTracker);
	}
}
