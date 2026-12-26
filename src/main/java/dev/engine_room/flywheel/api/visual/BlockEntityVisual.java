package dev.engine_room.flywheel.api.visual;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import dev.engine_room.flywheel.api.instance.Instance;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface BlockEntityVisual<T extends BlockEntity> extends Visual {
	void collectCrumblingInstances(Consumer<@Nullable Instance> consumer);
}
