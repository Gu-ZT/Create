package dev.engine_room.flywheel.lib.material;

import dev.engine_room.flywheel.api.material.CardinalLightingMode;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.material.Transparency;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;

public class SimpleMaterial implements Material {
	protected final Identifier texture;
	protected final boolean blur;
	protected final boolean mipmap;
	protected final boolean backfaceCulling;
	protected final boolean polygonOffset;
	protected final Transparency transparency;
	protected final boolean useOverlay;
	protected final boolean useLight;
	protected final CardinalLightingMode cardinalLightingMode;
	protected final boolean ambientOcclusion;

	protected SimpleMaterial(Builder builder) {
		this.texture = builder.texture;
		this.blur = builder.blur;
		this.mipmap = builder.mipmap;
		this.backfaceCulling = builder.backfaceCulling;
		this.polygonOffset = builder.polygonOffset;
		this.transparency = builder.transparency;
		this.useOverlay = builder.useOverlay;
		this.useLight = builder.useLight;
		this.cardinalLightingMode = builder.cardinalLightingMode;
		this.ambientOcclusion = builder.ambientOcclusion;
	}

	public static Builder builder() {
		return new Builder();
	}

	public static Builder builderOf(Material material) {
		return new Builder(material);
	}

	@Override
	public Identifier texture() {
		return texture;
	}

	@Override
	public boolean blur() {
		return blur;
	}

	@Override
	public boolean mipmap() {
		return mipmap;
	}

	@Override
	public boolean backfaceCulling() {
		return backfaceCulling;
	}

	@Override
	public boolean polygonOffset() {
		return polygonOffset;
	}

	@Override
	public Transparency transparency() {
		return transparency;
	}

	@Override
	public boolean useOverlay() {
		return useOverlay;
	}

	@Override
	public boolean useLight() {
		return useLight;
	}

	@Override
	public CardinalLightingMode cardinalLightingMode() {
		return cardinalLightingMode;
	}

	@Override
	public boolean ambientOcclusion() {
		return ambientOcclusion;
	}

	public static class Builder implements Material {
		protected Identifier texture = AtlasIds.BLOCKS;
		protected boolean blur = false;
		protected boolean mipmap = true;
		protected boolean backfaceCulling = true;
		protected boolean polygonOffset = false;
		protected Transparency transparency = Transparency.OPAQUE;
		protected boolean useOverlay = true;
		protected boolean useLight = true;
		protected CardinalLightingMode cardinalLightingMode = CardinalLightingMode.ENTITY;
		protected boolean ambientOcclusion = true;

		public Builder() {
		}

		public Builder(Material material) {
			copyFrom(material);
		}

		public Builder copyFrom(Material material) {
			this.texture = material.texture();
			this.blur = material.blur();
			this.mipmap = material.mipmap();
			this.backfaceCulling = material.backfaceCulling();
			this.polygonOffset = material.polygonOffset();
			this.transparency = material.transparency();
			this.useOverlay = material.useOverlay();
			this.useLight = material.useLight();
			this.cardinalLightingMode = material.cardinalLightingMode();
			this.ambientOcclusion = material.ambientOcclusion();
			return this;
		}

		public Builder texture(Identifier value) {
			this.texture = value;
			return this;
		}

		public Builder blur(boolean value) {
			this.blur = value;
			return this;
		}

		public Builder mipmap(boolean value) {
			this.mipmap = value;
			return this;
		}

		public Builder backfaceCulling(boolean value) {
			this.backfaceCulling = value;
			return this;
		}

		public Builder polygonOffset(boolean value) {
			this.polygonOffset = value;
			return this;
		}

		public Builder transparency(Transparency value) {
			this.transparency = value;
			return this;
		}

		public Builder useOverlay(boolean value) {
			this.useOverlay = value;
			return this;
		}

		public Builder useLight(boolean value) {
			this.useLight = value;
			return this;
		}

		@Deprecated(forRemoval = true)
		public Builder diffuse(boolean value) {
			return cardinalLightingMode(value ? CardinalLightingMode.ENTITY : CardinalLightingMode.OFF);
		}

		public Builder cardinalLightingMode(CardinalLightingMode value) {
			this.cardinalLightingMode = value;
			return this;
		}

		public Builder ambientOcclusion(boolean ambientOcclusion) {
			this.ambientOcclusion = ambientOcclusion;
			return this;
		}

		@Override
		public Identifier texture() {
			return texture;
		}

		@Override
		public boolean blur() {
			return blur;
		}

		@Override
		public boolean mipmap() {
			return mipmap;
		}

		@Override
		public boolean backfaceCulling() {
			return backfaceCulling;
		}

		@Override
		public boolean polygonOffset() {
			return polygonOffset;
		}

		@Override
		public Transparency transparency() {
			return transparency;
		}

		@Override
		public boolean useOverlay() {
			return useOverlay;
		}

		@Override
		public boolean useLight() {
			return useLight;
		}

		@Override
		public CardinalLightingMode cardinalLightingMode() {
			return cardinalLightingMode;
		}

		@Override
		public boolean ambientOcclusion() {
			return ambientOcclusion;
		}

		public SimpleMaterial build() {
			return new SimpleMaterial(this);
		}
	}
}
