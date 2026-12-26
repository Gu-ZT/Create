package com.simibubi.create.foundation.model;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.quad.BakedColors;
import net.neoforged.neoforge.client.model.quad.BakedNormals;

public final class BakedQuadHelper {

	public static final VertexFormat FORMAT = DefaultVertexFormat.BLOCK;
	public static final int VERTEX_STRIDE = 8;

	public static final int X_OFFSET = 0;
	public static final int Y_OFFSET = 1;
	public static final int Z_OFFSET = 2;
	public static final int COLOR_OFFSET = 3;
	public static final int U_OFFSET = 4;
	public static final int V_OFFSET = 5;
	public static final int LIGHT_OFFSET = 6;
	public static final int NORMAL_OFFSET = 7;

	private BakedQuadHelper() {}

	public static BakedQuad clone(BakedQuad quad) {
		return new BakedQuad(
			new Vector3f(quad.position0()),
			new Vector3f(quad.position1()),
			new Vector3f(quad.position2()),
			new Vector3f(quad.position3()),
			quad.packedUV0(),
			quad.packedUV1(),
			quad.packedUV2(),
			quad.packedUV3(),
			quad.direction(),
			quad.materialInfo(),
			quad.bakedNormals(),
			quad.bakedColors()
		);
	}

	public static BakedQuad withPositions(BakedQuad quad, Vector3fc p0, Vector3fc p1, Vector3fc p2, Vector3fc p3) {
		return new BakedQuad(
			p0, p1, p2, p3,
			quad.packedUV0(),
			quad.packedUV1(),
			quad.packedUV2(),
			quad.packedUV3(),
			quad.direction(),
			quad.materialInfo(),
			quad.bakedNormals(),
			quad.bakedColors()
		);
	}

	public static BakedQuad withUVs(BakedQuad quad, long uv0, long uv1, long uv2, long uv3) {
		return new BakedQuad(
			quad.position0(),
			quad.position1(),
			quad.position2(),
			quad.position3(),
			uv0, uv1, uv2, uv3,
			quad.direction(),
			quad.materialInfo(),
			quad.bakedNormals(),
			quad.bakedColors()
		);
	}

	public static BakedQuad withSprite(BakedQuad quad, TextureAtlasSprite newSprite, long uv0, long uv1, long uv2, long uv3) {
		BakedQuad.MaterialInfo oldInfo = quad.materialInfo();
		BakedQuad.MaterialInfo newInfo = new BakedQuad.MaterialInfo(
			newSprite,
			oldInfo.layer(),
			oldInfo.itemRenderType(),
			oldInfo.itemGlintRenderType(),
			oldInfo.itemGlintSpecialRenderType(),
			oldInfo.tintIndex(),
			oldInfo.shadeDirectionOverride(),
			oldInfo.lightEmission(),
			oldInfo.ambientOcclusion()
		);
		return new BakedQuad(
			quad.position0(),
			quad.position1(),
			quad.position2(),
			quad.position3(),
			uv0, uv1, uv2, uv3,
			quad.direction(),
			newInfo,
			quad.bakedNormals(),
			quad.bakedColors()
		);
	}

	public static int[] getVertices(BakedQuad quad) {
		int[] data = new int[4 * VERTEX_STRIDE];
		BakedNormals normals = quad.bakedNormals();
		BakedColors colors = quad.bakedColors();
		Vec3i dirNormal = quad.direction().getUnitVec3i();
		for (int v = 0; v < 4; v++) {
			Vector3fc pos = quad.position(v);
			long uv = quad.packedUV(v);
			int base = v * VERTEX_STRIDE;
			data[base + X_OFFSET] = Float.floatToRawIntBits(pos.x());
			data[base + Y_OFFSET] = Float.floatToRawIntBits(pos.y());
			data[base + Z_OFFSET] = Float.floatToRawIntBits(pos.z());
			data[base + COLOR_OFFSET] = colors.color(v);
			data[base + U_OFFSET] = Float.floatToRawIntBits(UVPair.unpackU(uv));
			data[base + V_OFFSET] = Float.floatToRawIntBits(UVPair.unpackV(uv));
			data[base + LIGHT_OFFSET] = quad.materialInfo().lightEmission();
			int packedNormal = normals.normal(v);
			if (BakedNormals.isUnspecified(packedNormal)) {
				setNormalXYZ(data, v, new Vec3(dirNormal.getX(), dirNormal.getY(), dirNormal.getZ()));
			} else {
				setNormalXYZ(data, v, new Vec3(
					BakedNormals.unpackX(packedNormal),
					BakedNormals.unpackY(packedNormal),
					BakedNormals.unpackZ(packedNormal)
				));
			}
		}
		return data;
	}

	public static BakedQuad cloneWithCustomGeometry(BakedQuad quad, int[] vertexData) {
		Vector3f[] positions = new Vector3f[4];
		long[] uvs = new long[4];
		int[] colors = new int[4];
		int[] normals = new int[4];
		for (int v = 0; v < 4; v++) {
			Vec3 xyz = getXYZ(vertexData, v);
			positions[v] = new Vector3f((float) xyz.x, (float) xyz.y, (float) xyz.z);
			uvs[v] = UVPair.pack(getU(vertexData, v), getV(vertexData, v));
			colors[v] = vertexData[v * VERTEX_STRIDE + COLOR_OFFSET];
			Vec3 normal = getNormalXYZ(vertexData, v);
			normals[v] = BakedNormals.pack((float) normal.x, (float) normal.y, (float) normal.z);
		}
		return new BakedQuad(
			positions[0], positions[1], positions[2], positions[3],
			uvs[0], uvs[1], uvs[2], uvs[3],
			quad.direction(),
			quad.materialInfo(),
			BakedNormals.of(normals[0], normals[1], normals[2], normals[3]),
			BakedColors.of(colors[0], colors[1], colors[2], colors[3])
		);
	}

	public static Vec3 getXYZ(BakedQuad quad, int vertex) {
		Vector3fc pos = quad.position(vertex);
		return new Vec3(pos.x(), pos.y(), pos.z());
	}

	public static float getU(BakedQuad quad, int vertex) {
		return UVPair.unpackU(quad.packedUV(vertex));
	}

	public static float getV(BakedQuad quad, int vertex) {
		return UVPair.unpackV(quad.packedUV(vertex));
	}

	public static Vec3 getNormalXYZ(BakedQuad quad, int vertex) {
		int packed = quad.bakedNormals().normal(vertex);
		if (BakedNormals.isUnspecified(packed)) {
			Vec3i n = quad.direction().getUnitVec3i();
			return new Vec3(n.getX(), n.getY(), n.getZ());
		}
		return new Vec3(BakedNormals.unpackX(packed), BakedNormals.unpackY(packed), BakedNormals.unpackZ(packed));
	}

	public static Vec3 getXYZ(int[] vertexData, int vertex) {
		float x = Float.intBitsToFloat(vertexData[vertex * VERTEX_STRIDE + X_OFFSET]);
		float y = Float.intBitsToFloat(vertexData[vertex * VERTEX_STRIDE + Y_OFFSET]);
		float z = Float.intBitsToFloat(vertexData[vertex * VERTEX_STRIDE + Z_OFFSET]);
		return new Vec3(x, y, z);
	}

	public static void setXYZ(int[] vertexData, int vertex, Vec3 xyz) {
		vertexData[vertex * VERTEX_STRIDE + X_OFFSET] = Float.floatToRawIntBits((float) xyz.x);
		vertexData[vertex * VERTEX_STRIDE + Y_OFFSET] = Float.floatToRawIntBits((float) xyz.y);
		vertexData[vertex * VERTEX_STRIDE + Z_OFFSET] = Float.floatToRawIntBits((float) xyz.z);
	}

	public static Vec3 getNormalXYZ(int[] vertexData, int vertex) {
		int data = vertexData[vertex * VERTEX_STRIDE + NORMAL_OFFSET];
		float x = (byte) (data >> 24 & 0xFF) / 127f;
		float y = (byte) (data >> 16 & 0xFF) / 127f;
		float z = (byte) (data >> 8 & 0xFF) / 127f;
		return new Vec3(x, y, z);
	}

	public static void setNormalXYZ(int[] vertexData, int vertex, Vec3 xyz) {
		int x = Byte.toUnsignedInt((byte) (Math.clamp(xyz.x, -1.0f, 1.0f) * 127));
		int y = Byte.toUnsignedInt((byte) (Math.clamp(xyz.y, -1.0f, 1.0f) * 127));
		int z = Byte.toUnsignedInt((byte) (Math.clamp(xyz.z, -1.0f, 1.0f) * 127));
		int data = (x << 24) | (y << 16) | (z << 8);
		vertexData[vertex * VERTEX_STRIDE + NORMAL_OFFSET] = data;
	}

	public static float getU(int[] vertexData, int vertex) {
		return Float.intBitsToFloat(vertexData[vertex * VERTEX_STRIDE + U_OFFSET]);
	}

	public static float getV(int[] vertexData, int vertex) {
		return Float.intBitsToFloat(vertexData[vertex * VERTEX_STRIDE + V_OFFSET]);
	}

	public static void setU(int[] vertexData, int vertex, float u) {
		vertexData[vertex * VERTEX_STRIDE + U_OFFSET] = Float.floatToRawIntBits(u);
	}

	public static void setV(int[] vertexData, int vertex, float v) {
		vertexData[vertex * VERTEX_STRIDE + V_OFFSET] = Float.floatToRawIntBits(v);
	}

}
