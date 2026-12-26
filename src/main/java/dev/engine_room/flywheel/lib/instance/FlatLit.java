package dev.engine_room.flywheel.lib.instance;

import net.minecraft.util.LightCoordsUtil;

public interface FlatLit {
	FlatLit light(int packedLight);

	default FlatLit light(int blockLight, int skyLight) {
		return light(LightCoordsUtil.pack(blockLight, skyLight));
	}
}
