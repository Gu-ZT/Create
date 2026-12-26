package com.simibubi.create.content.logistics.factoryBoard;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelState;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelType;
import com.simibubi.create.foundation.model.BakedModelWrapperWithData;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.math.VecHelper;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.model.data.ModelData;

public class FactoryPanelModel extends BakedModelWrapperWithData {

	public FactoryPanelModel(BlockStateModel originalModel) {
		super(originalModel);
	}

	@Override
	protected ModelData.Builder gatherModelData(ModelData.Builder builder, BlockAndTintGetter world, BlockPos pos,
		BlockState state, ModelData blockEntityData) {
		return builder;
	}

	@Override
	public void collectParts(BlockAndTintGetter world, BlockPos pos, BlockState state, RandomSource rand,
		List<BlockStateModelPart> parts) {
		super.collectParts(world, pos, state, rand, parts);
		boolean ponder = world instanceof PonderLevel;
		QuadCollection.Builder builder = new QuadCollection.Builder();
		boolean addedAny = false;

		for (PanelSlot panelSlot : PanelSlot.values()) {
			FactoryPanelBehaviour behaviour = FactoryPanelBehaviour.at(world, new FactoryPanelPosition(pos, panelSlot));
			if (behaviour == null)
				continue;
			PanelState panelState = behaviour.count == 0 ? PanelState.PASSIVE : PanelState.ACTIVE;
			PanelType type = behaviour.panelBE().restocker ? PanelType.PACKAGER : PanelType.NETWORK;
			addPanel(builder, state, panelSlot, type, panelState, rand, ponder);
			addedAny = true;
		}

		if (addedAny)
			parts.add(new SimpleModelWrapper(builder.build(), !ponder, particleMaterial()));
	}

	public void addPanel(QuadCollection.Builder builder, BlockState state, PanelSlot slot, PanelType type,
		PanelState panelState, RandomSource rand, boolean ponder) {
		PartialModel factoryPanel = panelState == PanelState.PASSIVE
			? type == PanelType.NETWORK ? AllPartialModels.FACTORY_PANEL : AllPartialModels.FACTORY_PANEL_RESTOCKER
			: type == PanelType.NETWORK ? AllPartialModels.FACTORY_PANEL_WITH_BULB
				: AllPartialModels.FACTORY_PANEL_RESTOCKER_WITH_BULB;

		BlockStateModel model = factoryPanel.get();
		if (model == null)
			return;

		List<BlockStateModelPart> panelParts = new ArrayList<>();
		model.collectParts(rand, panelParts);

		float xRot = Mth.RAD_TO_DEG * FactoryPanelBlock.getXRot(state);
		float yRot = Mth.RAD_TO_DEG * FactoryPanelBlock.getYRot(state);

		for (BlockStateModelPart part : panelParts) {
			for (BakedQuad bakedQuad : part.getQuads(null)) {
				builder.addUnculledFace(transformQuad(bakedQuad, slot, xRot, yRot, ponder));
			}
			for (Direction dir : Direction.values()) {
				for (BakedQuad bakedQuad : part.getQuads(dir)) {
					builder.addUnculledFace(transformQuad(bakedQuad, slot, xRot, yRot, ponder));
				}
			}
		}
	}

	private static BakedQuad transformQuad(BakedQuad bakedQuad, PanelSlot slot, float xRot, float yRot, boolean ponder) {
		Vec3 quadNormal = Vec3.atLowerCornerOf(bakedQuad.direction().getUnitVec3i());
		quadNormal = VecHelper.rotate(quadNormal, 180, Axis.Y);
		quadNormal = VecHelper.rotate(quadNormal, xRot + 90, Axis.X);
		quadNormal = VecHelper.rotate(quadNormal, yRot, Axis.Y);
		Direction newNormal = Direction.getApproximateNearest((float) quadNormal.x, (float) quadNormal.y, (float) quadNormal.z);

		Vector3f[] positions = new Vector3f[4];
		for (int i = 0; i < 4; i++) {
			Vector3fc p = bakedQuad.position(i);
			Vec3 vertex = new Vec3(p.x(), p.y(), p.z());
			vertex = vertex.add(slot.xOffset * .5, 0, slot.yOffset * .5);
			vertex = VecHelper.rotateCentered(vertex, 180, Axis.Y);
			vertex = VecHelper.rotateCentered(vertex, xRot + 90, Axis.X);
			vertex = VecHelper.rotateCentered(vertex, yRot, Axis.Y);
			positions[i] = new Vector3f((float) vertex.x, (float) vertex.y, (float) vertex.z);
		}

		BakedQuad.MaterialInfo origInfo = bakedQuad.materialInfo();
		BakedQuad.MaterialInfo newInfo = new BakedQuad.MaterialInfo(
			origInfo.sprite(),
			origInfo.layer(),
			origInfo.itemRenderType(),
			origInfo.itemGlintRenderType(),
			origInfo.itemGlintSpecialRenderType(),
			origInfo.tintIndex(),
			origInfo.shadeDirectionOverride(),
			origInfo.lightEmission(),
			!ponder && origInfo.ambientOcclusion()
		);

		return new BakedQuad(
			positions[0], positions[1], positions[2], positions[3],
			bakedQuad.packedUV0(), bakedQuad.packedUV1(), bakedQuad.packedUV2(), bakedQuad.packedUV3(),
			newNormal, newInfo
		);
	}

}
