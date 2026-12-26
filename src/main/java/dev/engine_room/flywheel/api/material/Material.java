package dev.engine_room.flywheel.api.material;

import net.minecraft.resources.Identifier;

public interface Material {
	Identifier texture();

	boolean blur();

	boolean mipmap();

	boolean backfaceCulling();

	boolean polygonOffset();

	Transparency transparency();

	boolean useOverlay();

	boolean useLight();

	CardinalLightingMode cardinalLightingMode();

	default boolean ambientOcclusion() {
		return true;
	}
}
