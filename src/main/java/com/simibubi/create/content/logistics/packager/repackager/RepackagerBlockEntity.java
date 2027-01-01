package com.simibubi.create.content.logistics.packager.repackager;

import java.util.List;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.crate.BottomlessItemHandler;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerItemHandler;
import com.simibubi.create.content.logistics.packager.PackagingRequest;

import com.simibubi.create.compat.computercraft.events.RepackageEvent;
import com.simibubi.create.compat.computercraft.events.PackageEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class RepackagerBlockEntity extends PackagerBlockEntity {

	public PackageRepackageHelper repackageHelper;

	public RepackagerBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
		super(typeIn, pos, state);
		repackageHelper = new PackageRepackageHelper();
	}

	public boolean unwrapBox(ItemStack box, boolean simulate) {
		if (animationTicks > 0)
			return false;

		ResourceHandler<ItemResource> targetInv = targetInventory.getInventory();
		if (targetInv == null || targetInv instanceof PackagerItemHandler)
			return false;

		boolean targetIsCreativeCrate = targetInv instanceof BottomlessItemHandler;
		boolean anySpace = false;

		ItemResource boxRes = ItemResource.of(box);
		if (!boxRes.isEmpty()) {
			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				for (int slot = 0; slot < targetInv.size(); slot++) {
					int inserted = targetInv.insert(slot, boxRes, box.getCount(), tx);
					if (inserted < box.getCount())
						continue;
					anySpace = true;
					if (!simulate)
						tx.commit();
					break;
				}
			}
		}

		if (!targetIsCreativeCrate && !anySpace)
			return false;
		if (simulate)
			return true;

		computerBehaviour.prepareComputerEvent(new PackageEvent(box, "package_received"));
		previouslyUnwrapped = box;
		animationInward = true;
		animationTicks = CYCLE;
		notifyUpdate();
		return true;
	}

	@Override
	public void recheckIfLinksPresent() {
	}

	@Override
	public boolean redstoneModeActive() {
		return true;
	}

	public void attemptToSend(List<PackagingRequest> queuedRequests) {
		if (!heldBox.isEmpty() || animationTicks != 0 || buttonCooldown > 0)
			return;
		if (!queuedExitingPackages.isEmpty())
			return;

		ResourceHandler<ItemResource> targetInv = targetInventory.getInventory();
		if (targetInv == null || targetInv instanceof PackagerItemHandler)
			return;

		attemptToRepackage(targetInv);
		if (heldBox.isEmpty())
			return;

		updateSignAddress();
		if (!signBasedAddress.isBlank())
			PackageItem.addAddress(heldBox, signBasedAddress);
	}

	protected void attemptToRepackage(ResourceHandler<ItemResource> targetInv) {
		repackageHelper.clear();
		int completedOrderId = -1;

		for (int slot = 0; slot < targetInv.size(); slot++) {
			ItemResource res = targetInv.getResource(slot);
			if (res.isEmpty() || !(res.getItem() instanceof PackageItem))
				continue;
			ItemStack extracted;
			try (Transaction simTx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				int amt = targetInv.extract(slot, res, 1, simTx);
				if (amt <= 0)
					continue;
				extracted = res.toStack(amt);
			}

			if (!repackageHelper.isFragmented(extracted)) {
				try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
					if (targetInv.extract(slot, res, 1, tx) > 0)
						tx.commit();
				}
				heldBox = extracted.copy();
				animationInward = false;
				animationTicks = CYCLE;
				notifyUpdate();
				return;
			}

			completedOrderId = repackageHelper.addPackageFragment(extracted);
			if (completedOrderId != -1)
				break;
		}

		if (completedOrderId == -1)
			return;

		List<BigItemStack> boxesToExport = repackageHelper.repack(completedOrderId, level.getRandom());

		for (int slot = 0; slot < targetInv.size(); slot++) {
			ItemResource res = targetInv.getResource(slot);
			if (res.isEmpty() || !(res.getItem() instanceof PackageItem))
				continue;
			ItemStack extracted;
			try (Transaction simTx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				int amt = targetInv.extract(slot, res, 1, simTx);
				if (amt <= 0)
					continue;
				extracted = res.toStack(amt);
			}
			if (PackageItem.getOrderId(extracted) != completedOrderId)
				continue;
			try (Transaction tx = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
				if (targetInv.extract(slot, res, 1, tx) > 0)
					tx.commit();
			}
		}

		if (boxesToExport.isEmpty())
			return;

		if (computerBehaviour.hasAttachedComputer()) {
			for (BigItemStack box : boxesToExport) {
				computerBehaviour.prepareComputerEvent(new RepackageEvent(box.stack, box.count));
			}
		}
		queuedExitingPackages.addAll(boxesToExport);
		notifyUpdate();
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(
			Capabilities.Item.BLOCK,
			AllBlockEntityTypes.REPACKAGER.get(),
			(be, context) -> be.inventory
		);
		// CC:Tweaked peripheral capability gated off for Milestone 1 (cc_tweaked_enable=false)
	}

}
