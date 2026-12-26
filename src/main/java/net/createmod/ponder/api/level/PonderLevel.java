package net.createmod.ponder.api.level;

import net.createmod.catnip.levelWrappers.SchematicLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class PonderLevel extends SchematicLevel {
	public PonderLevel(BlockPos anchor, Level original) {
		super(anchor, original);
	}
}
