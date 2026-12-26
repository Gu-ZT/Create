package net.createmod.ponder.api.registration;

import java.util.function.Predicate;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

public interface IndexExclusionHelper {
	default IndexExclusionHelper exclude(ItemLike item) {
		return this;
	}

	default IndexExclusionHelper excludeBlockVariants(Class<? extends Block> blockClazz, ItemLike ignored) {
		return this;
	}

	default IndexExclusionHelper exclude(Predicate<ItemLike> predicate) {
		return this;
	}
}
