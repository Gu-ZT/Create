package dev.engine_room.flywheel.api.model;

import java.util.List;

import org.joml.Vector4fc;

import dev.engine_room.flywheel.api.material.Material;

public interface Model {
	List<ConfiguredMesh> meshes();

	Vector4fc boundingSphere();

	record ConfiguredMesh(Material material, Mesh mesh) {
	}
}
