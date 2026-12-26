package dev.engine_room.flywheel.api.visualization;

import org.joml.Matrix3fc;
import org.joml.Matrix4fc;

import dev.engine_room.flywheel.api.backend.BackendImplemented;

@BackendImplemented
public interface VisualEmbedding extends VisualizationContext {
	void transforms(Matrix4fc pose, Matrix3fc normal);

	void delete();
}
