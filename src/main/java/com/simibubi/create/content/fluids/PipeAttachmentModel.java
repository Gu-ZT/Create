package com.simibubi.create.content.fluids;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes.ComponentPartials;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.model.BakedModelWrapperWithData;

import net.createmod.catnip.data.Iterate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelData.Builder;
import net.neoforged.neoforge.model.data.ModelProperty;

public class PipeAttachmentModel extends BakedModelWrapperWithData {

	private static final ModelProperty<PipeModelData> PIPE_PROPERTY = new ModelProperty<>();
	private boolean ao;

	public static PipeAttachmentModel withAO(BlockStateModel template) {
		return new PipeAttachmentModel(template, true);
	}

	public static PipeAttachmentModel withoutAO(BlockStateModel template) {
		return new PipeAttachmentModel(template, false);
	}

	public PipeAttachmentModel(BlockStateModel template, boolean ao) {
		super(template);
		this.ao = ao;
	}

	@Override
	protected ModelData.Builder gatherModelData(Builder builder, BlockAndTintGetter world, BlockPos pos, BlockState state,
												ModelData blockEntityData) {
		return builder.with(PIPE_PROPERTY, createPipeData(world, pos, state));
	}

	private PipeModelData createPipeData(BlockAndTintGetter world, BlockPos pos, BlockState state) {
		PipeModelData data = new PipeModelData();
		FluidTransportBehaviour transport = BlockEntityBehaviour.get(world, pos, FluidTransportBehaviour.TYPE);
		BracketedBlockEntityBehaviour bracket = BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE);

		if (transport != null)
			for (Direction d : Iterate.directions)
				data.putAttachment(d, transport.getRenderedRimAttachment(world, pos, state, d));
		if (bracket != null)
			data.putBracket(bracket.getBracket());

		data.setEncased(FluidPipeBlock.shouldDrawCasing(world, pos, state));
		return data;
	}

	@Override
	public void collectParts(
		BlockAndTintGetter level,
		BlockPos pos,
		BlockState state,
		RandomSource rand,
		List<BlockStateModelPart> parts
	) {
		List<BlockStateModelPart> collected = new ArrayList<>();
		super.collectParts(level, pos, state, rand, collected);

		PipeModelData pipeData = createPipeData(level, pos, state);
		BlockStateModel bracket = pipeData.getBracket();
		if (bracket != null)
			bracket.collectParts(level, pos, state, rand, collected);

		for (Direction d : Iterate.directions) {
			AttachmentTypes type = pipeData.getAttachment(d);
			for (ComponentPartials partial : type.partials) {
				AllPartialModels.PIPE_ATTACHMENTS.get(partial)
					.get(d)
					.get()
					.collectParts(level, pos, state, rand, collected);
			}
		}

		if (pipeData.isEncased())
			AllPartialModels.FLUID_PIPE_CASING.get()
				.collectParts(level, pos, state, rand, collected);

		if (!ao) {
			for (BlockStateModelPart part : collected) {
				parts.add(withAOFlag(part, false));
			}
		} else {
			parts.addAll(collected);
		}
	}

	private static BlockStateModelPart withAOFlag(BlockStateModelPart part, boolean useAO) {
		if (part.useAmbientOcclusion() == useAO)
			return part;
		QuadCollection.Builder builder = new QuadCollection.Builder();
		for (Direction side : Iterate.directions) {
			for (BakedQuad quad : part.getQuads(side)) {
				builder.addCulledFace(side, quad);
			}
		}
		for (BakedQuad quad : part.getQuads(null)) {
			builder.addUnculledFace(quad);
		}
		return new SimpleModelWrapper(builder.build(), useAO, part.particleMaterial());
	}

	private static class PipeModelData {
		private AttachmentTypes[] attachments;
		private boolean encased;
		private BlockStateModel bracket;

		public PipeModelData() {
			attachments = new AttachmentTypes[6];
			Arrays.fill(attachments, AttachmentTypes.NONE);
		}

		public void putBracket(BlockState state) {
			if (state != null) {
				this.bracket = Minecraft.getInstance()
					.getModelManager()
					.getBlockStateModelSet()
					.get(state);
			}
		}

		public BlockStateModel getBracket() {
			return bracket;
		}

		public void putAttachment(Direction face, AttachmentTypes rim) {
			attachments[face.get3DDataValue()] = rim;
		}

		public AttachmentTypes getAttachment(Direction face) {
			return attachments[face.get3DDataValue()];
		}

		public void setEncased(boolean encased) {
			this.encased = encased;
		}

		public boolean isEncased() {
			return encased;
		}
	}

}
