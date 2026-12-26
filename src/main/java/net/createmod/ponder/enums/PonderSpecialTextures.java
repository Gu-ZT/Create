package net.createmod.ponder.enums;

import net.createmod.catnip.render.BindableTexture;
import net.minecraft.resources.Identifier;

public enum PonderSpecialTextures implements BindableTexture {
	BLANK("blank.png");

	public static final String ASSET_PATH = "textures/special/";
	private final Identifier location;

	PonderSpecialTextures(String filename) {
		this.location = Identifier.fromNamespaceAndPath("create", ASSET_PATH + filename);
	}

	@Override
	public Identifier getLocation() {
		return location;
	}
}
