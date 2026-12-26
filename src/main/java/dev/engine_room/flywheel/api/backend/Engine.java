package dev.engine_room.flywheel.api.backend;

import java.util.List;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Range;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.task.Plan;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LightLayer;

@BackendImplemented
public interface Engine {
	VisualizationContext createVisualizationContext();

	Plan<RenderContext> createFramePlan();

	Vec3i renderOrigin();

	boolean updateRenderOrigin(CameraRenderState cameraRenderState);

	void lightSections(LongSet sections);

	void onLightUpdate(SectionPos sectionPos, LightLayer layer);

	void render(RenderContext context);

	void renderCrumbling(RenderContext context, List<CrumblingBlock> crumblingBlocks);

	void delete();

	@ApiStatus.NonExtendable
	interface CrumblingBlock {
		BlockPos pos();

		@Range(from = 0, to = 9)
		int progress();

		List<Instance> instances();
	}
}
