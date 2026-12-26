package net.createmod.ponder;

import net.createmod.catnip.render.SuperByteBufferCache;
import net.createmod.ponder.render.VirtualRenderHelper;

public class PonderClient {
	public static void invalidateRenderers() {
		SuperByteBufferCache.getInstance().invalidate();
		VirtualRenderHelper.destroyCaches();
	}
}
