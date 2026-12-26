package dev.engine_room.flywheel.api.model;

import org.joml.Vector4fc;

import dev.engine_room.flywheel.api.vertex.MutableVertexList;

public interface Mesh {
	int vertexCount();

	void write(MutableVertexList vertexList);

	IndexSequence indexSequence();

	int indexCount();

	Vector4fc boundingSphere();
}
