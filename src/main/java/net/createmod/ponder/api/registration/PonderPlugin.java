package net.createmod.ponder.api.registration;

import net.minecraft.resources.Identifier;

public interface PonderPlugin {
	String getModId();

	default void registerScenes(PonderSceneRegistrationHelper<Identifier> helper) {}

	default void registerTags(PonderTagRegistrationHelper<Identifier> helper) {}

	default void registerSharedText(SharedTextRegistrationHelper helper) {}

	default void onPonderLevelRestore(net.createmod.ponder.api.level.PonderLevel ponderLevel) {}

	default void indexExclusions(IndexExclusionHelper helper) {}
}
