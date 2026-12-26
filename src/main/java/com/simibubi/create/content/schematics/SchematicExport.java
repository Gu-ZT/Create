package com.simibubi.create.content.schematics;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.foundation.utility.FilesHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SchematicExport {
	/**
	 * Save a schematic to a file from a world.
	 *
	 * @param dir       the directory the schematic will be created in
	 * @param fileName  the ideal name of the schematic, may not be the name of the created file
	 * @param overwrite whether overwriting an existing schematic is allowed
	 * @param level     the level where the schematic structure is placed
	 * @param first     the first corner of the schematic area
	 * @param second    the second corner of the schematic area
	 * @return a SchematicExportResult, or null if an error occurred.
	 */
	@Nullable
	public static SchematicExportResult saveSchematic(Path dir, String fileName, boolean overwrite, Level level, BlockPos first, BlockPos second) {
		BoundingBox bb = BoundingBox.fromCorners(first, second);
		BlockPos origin = new BlockPos(bb.minX(), bb.minY(), bb.minZ());
		BlockPos bounds = new BlockPos(bb.getXSpan(), bb.getYSpan(), bb.getZSpan());

		CompoundTag data;
		if (level instanceof ServerLevel serverLevel) {
			StructureTemplate structure = StructureTemplate.createFromWorld(
				serverLevel, origin, bounds, "", true, List.of(Blocks.AIR));
			data = structure.save(new CompoundTag());
		} else {
			data = saveClientLevelToStructureTag(level, origin, bounds);
		}
		SchematicAndQuillItem.replaceStructureVoidWithAir(data);
		SchematicAndQuillItem.clampGlueBoxes(level, new AABB(Vec3.atLowerCornerOf(origin), Vec3.atLowerCornerOf(origin.offset(bounds))), data);

		if (fileName.isEmpty())
			fileName = CreateLang.translateDirect("schematicAndQuill.fallbackName").getString();
		if (!overwrite)
			fileName = FilesHelper.findFirstValidFilename(fileName, dir, "nbt");
		if (!fileName.endsWith(".nbt"))
			fileName += ".nbt";
		Path file = dir.resolve(fileName).toAbsolutePath();

		try {
			Files.createDirectories(dir);
			boolean overwritten = Files.deleteIfExists(file);
			try (OutputStream out = Files.newOutputStream(file, StandardOpenOption.CREATE)) {
				NbtIo.writeCompressed(data, out);
			}
			return new SchematicExportResult(file, dir, fileName, overwritten, origin, bounds);
		} catch (IOException e) {
			Create.LOGGER.error("An error occurred while saving schematic [" + fileName + "]", e);
			return null;
		}
	}

	private static CompoundTag saveClientLevelToStructureTag(Level level, BlockPos origin, BlockPos bounds) {
		CompoundTag root = new CompoundTag();
		ListTag sizeTag = new ListTag();
		sizeTag.add(IntTag.valueOf(bounds.getX()));
		sizeTag.add(IntTag.valueOf(bounds.getY()));
		sizeTag.add(IntTag.valueOf(bounds.getZ()));
		root.put(StructureTemplate.SIZE_TAG, sizeTag);

		ListTag paletteTag = new ListTag();
		Map<BlockState, Integer> paletteMap = new HashMap<>();
		ListTag blocksTag = new ListTag();

		BlockPos maxCorner = origin.offset(bounds).offset(-1, -1, -1);
		for (BlockPos pos : BlockPos.betweenClosed(origin, maxCorner)) {
			BlockState state = level.getBlockState(pos);
			if (state.is(Blocks.AIR))
				continue;
			int stateIdx = paletteMap.computeIfAbsent(state, s -> {
				int idx = paletteTag.size();
				paletteTag.add(NbtUtils.writeBlockState(s));
				return idx;
			});
			BlockPos rel = pos.subtract(origin);
			CompoundTag blockTag = new CompoundTag();
			ListTag posList = new ListTag();
			posList.add(IntTag.valueOf(rel.getX()));
			posList.add(IntTag.valueOf(rel.getY()));
			posList.add(IntTag.valueOf(rel.getZ()));
			blockTag.put(StructureTemplate.BLOCK_TAG_POS, posList);
			blockTag.putInt(StructureTemplate.BLOCK_TAG_STATE, stateIdx);

			BlockEntity be = level.getBlockEntity(pos);
			if (be != null) {
				TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
				be.saveWithId(output);
				blockTag.put(StructureTemplate.BLOCK_TAG_NBT, output.buildResult());
			}
			blocksTag.add(blockTag);
		}
		root.put(StructureTemplate.PALETTE_TAG, paletteTag);
		root.put(StructureTemplate.BLOCKS_TAG, blocksTag);

		ListTag entitiesTag = new ListTag();
		List<Entity> entities = level.getEntitiesOfClass(Entity.class, AABB.encapsulatingFullBlocks(origin, maxCorner), e -> !(e instanceof Player));
		for (Entity entity : entities) {
			Vec3 relPos = new Vec3(entity.getX() - origin.getX(), entity.getY() - origin.getY(), entity.getZ() - origin.getZ());
			TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
			entity.save(output);
			BlockPos blockPos = entity instanceof Painting painting ? painting.getPos().subtract(origin) : BlockPos.containing(relPos);

			CompoundTag entityTag = new CompoundTag();
			ListTag posList = new ListTag();
			posList.add(DoubleTag.valueOf(relPos.x));
			posList.add(DoubleTag.valueOf(relPos.y));
			posList.add(DoubleTag.valueOf(relPos.z));
			entityTag.put(StructureTemplate.ENTITY_TAG_POS, posList);

			ListTag bposList = new ListTag();
			bposList.add(IntTag.valueOf(blockPos.getX()));
			bposList.add(IntTag.valueOf(blockPos.getY()));
			bposList.add(IntTag.valueOf(blockPos.getZ()));
			entityTag.put(StructureTemplate.ENTITY_TAG_BLOCKPOS, bposList);
			entityTag.put(StructureTemplate.ENTITY_TAG_NBT, output.buildResult().copy());
			entitiesTag.add(entityTag);
		}
		root.put(StructureTemplate.ENTITIES_TAG, entitiesTag);
		NbtUtils.addCurrentDataVersion(root);
		return root;
	}

	public record SchematicExportResult(Path file, Path dir, String fileName, boolean overwritten, BlockPos origin,
										BlockPos bounds) {
	}
}
