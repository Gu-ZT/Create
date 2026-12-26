package dev.engine_room.flywheel.lib.model.baked;

import java.util.concurrent.ConcurrentMap;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.UnknownNullability;

import com.google.common.collect.MapMaker;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

/**
 * A helper class for loading and accessing JSON models not directly used by any blocks or items.
 *
 * <p>Creating a PartialModel registers a {@link StandaloneModelKey} backed by
 * {@link SimpleUnbakedStandaloneModel#blockStateModel(Identifier)} (which bakes via
 * {@link SimpleModelWrapper} and wraps in a {@code SingleVariant}).
 *
 * <p>Once Minecraft has finished baking all models, {@link #refreshAll(ModelEvent.BakingCompleted)}
 * populates every registered PartialModel's {@link BlockStateModel}.
 */
@ApiStatus.NonExtendable
public class PartialModel {
	private static final ConcurrentMap<Identifier, PartialModel> ALL = new MapMaker().weakValues().makeMap();

	private final Identifier modelId;
	private final StandaloneModelKey<BlockStateModel> key;

	@UnknownNullability
	private volatile BlockStateModel blockStateModel;

	private PartialModel(Identifier modelId) {
		this.modelId = modelId;
		this.key = new StandaloneModelKey<>(modelId::toString);
	}

	public static PartialModel of(Identifier modelId) {
		return ALL.computeIfAbsent(modelId, PartialModel::new);
	}

	@UnknownNullability
	public BlockStateModel get() {
		return blockStateModel;
	}

	public Identifier modelId() {
		return modelId;
	}

	/**
	 * Alias for {@link #modelId()} for 1.21 compatibility.
	 */
	public Identifier modelLocation() {
		return modelId;
	}

	public StandaloneModelKey<BlockStateModel> key() {
		return key;
	}

	public static void registerAll(ModelEvent.RegisterStandalone event) {
		for (PartialModel partial : ALL.values()) {
			event.register(partial.key, SimpleUnbakedStandaloneModel.blockStateModel(partial.modelId));
		}
	}

	public static void refreshAll(ModelEvent.BakingCompleted event) {
		ModelManager modelManager = event.getModelManager();
		for (PartialModel partial : ALL.values()) {
			partial.blockStateModel = modelManager.getStandaloneModel(partial.key);
		}
	}
}
