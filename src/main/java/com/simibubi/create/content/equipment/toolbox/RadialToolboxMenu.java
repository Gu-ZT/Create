package com.simibubi.create.content.equipment.toolbox;

import static com.simibubi.create.content.equipment.toolbox.ToolboxInventory.STACKS_PER_COMPARTMENT;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.utility.CreateLang;

import dev.anvilcraft.lib.v2.wheel.api.WheelEntryRenderer;
import dev.anvilcraft.lib.v2.wheel.api.WheelMenuBuilder;
import dev.anvilcraft.lib.v2.wheel.api.WheelMenuModel;
import dev.anvilcraft.lib.v2.wheel.api.WheelOpenMode;
import dev.anvilcraft.lib.v2.wheel.client.gui.screen.WheelScreen;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Create's toolbox radial menu rebuilt on AnvilLib's 26.4.1 Vulkan+OpenGL-safe {@link WheelScreen}.
 */
public class RadialToolboxMenu extends WheelScreen {

	private static final int UNEQUIP = -5;

	private int scrollSlot = 0;

	public RadialToolboxMenu(List<ToolboxBlockEntity> toolboxes, State state, @Nullable ToolboxBlockEntity selectedBox) {
		super(buildModel(toolboxes, state, selectedBox), WheelOpenMode.HOLD);
	}

	public void prevSlot(int slot) {
		scrollSlot = slot;
	}

	@Override
	protected int initialEntryIndex() {
		return scrollSlot;
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		if (AllKeys.TOOLBELT.getKeybind().matches(event)) {
			triggerFromHoldRelease();
			ToolboxHandlerClient.COOLDOWN = 2;
			return true;
		}
		return super.keyReleased(event);
	}

	private static WheelMenuModel buildModel(
		List<ToolboxBlockEntity> toolboxes,
		State state,
		@Nullable ToolboxBlockEntity selectedBox
	) {
		WheelMenuBuilder builder = WheelMenuBuilder.create();

		if (state == State.DETACH) {
			builder.withoutFocus()
				.action(
					"detach",
					CreateLang.translateDirect("toolbox.detach").withStyle(ChatFormatting.GOLD),
					iconRenderer(AllIcons.I_DISABLE),
					ctx -> sendEquip(null, UNEQUIP)
				);
			return builder.build();
		}

		if (state == State.SELECT_BOX) {
			builder.withoutFocus();
			for (int i = 0; i < toolboxes.size(); i++) {
				ToolboxBlockEntity box = toolboxes.get(i);
				ItemStack boxStack = AllBlocks.TOOLBOXES.get(box.getColor()).asStack();
				builder.submenu(
					"box_" + i,
					box.getDisplayName(),
					itemRenderer(boxStack),
					sub -> addBoxEntries(sub, box)
				);
			}
			builder.action(
				"deposit_all",
				CreateLang.translateDirect("toolbox.depositAll").withStyle(ChatFormatting.GOLD),
				iconRenderer(AllIcons.I_TOOLBOX),
				ctx -> {
					toolboxes.forEach(be -> CatnipServices.NETWORK.sendToServer(new ToolboxDisposeAllPacket(be.getBlockPos())));
					ToolboxHandlerClient.COOLDOWN = 2;
				}
			);
			return builder.build();
		}

		if (selectedBox != null) {
			builder.focusTarget(selectedBox.getBlockPos());
			ToolboxInventory inv = selectedBox.inventory;
			for (int slot = 0; slot < 8; slot++) {
				ItemStack filter = inv.filters.get(slot);
				if (filter.isEmpty())
					continue;
				if (inv.getStackInSlot(slot * STACKS_PER_COMPARTMENT).isEmpty())
					continue;
				int slotIndex = slot;
				ItemStack iconStack = filter.copy();
				builder.action(
					"slot_" + slotIndex,
					filter.getHoverName(),
					itemRenderer(iconStack),
					ctx -> sendEquip(selectedBox.getBlockPos(), slotIndex)
				);
			}

			if (state == State.SELECT_ITEM_UNEQUIP) {
				Minecraft mc = Minecraft.getInstance();
				Component heldName = mc.player != null
					? mc.player.getMainHandItem().getHoverName()
					: Component.empty();
				builder.action(
					"unequip",
					CreateLang.translateDirect("toolbox.unequip", heldName).withStyle(ChatFormatting.GOLD),
					iconRenderer(AllIcons.I_FLIP),
					ctx -> sendEquip(selectedBox.getBlockPos(), UNEQUIP)
				);
			}

			builder.action(
				"deposit",
				CreateLang.translateDirect("toolbox.depositBox").withStyle(ChatFormatting.GOLD),
				iconRenderer(AllIcons.I_TOOLBOX),
				ctx -> {
					CatnipServices.NETWORK.sendToServer(new ToolboxDisposeAllPacket(selectedBox.getBlockPos()));
					ToolboxHandlerClient.COOLDOWN = 2;
				}
			);

			if (toolboxes.size() > 1) {
				for (int i = 0; i < toolboxes.size(); i++) {
					ToolboxBlockEntity other = toolboxes.get(i);
					if (other == selectedBox)
						continue;
					ItemStack boxStack = AllBlocks.TOOLBOXES.get(other.getColor()).asStack();
					builder.submenu(
						"other_box_" + i,
						other.getDisplayName(),
						itemRenderer(boxStack),
						sub -> addBoxEntries(sub, other)
					);
				}
			}
		} else {
			builder.withoutFocus();
		}

		return builder.build();
	}

	private static void addBoxEntries(WheelMenuBuilder.WheelSubmenuBuilder sub, ToolboxBlockEntity box) {
		ToolboxInventory inv = box.inventory;
		for (int slot = 0; slot < 8; slot++) {
			ItemStack filter = inv.filters.get(slot);
			if (filter.isEmpty())
				continue;
			if (inv.getStackInSlot(slot * STACKS_PER_COMPARTMENT).isEmpty())
				continue;
			int slotIndex = slot;
			ItemStack iconStack = filter.copy();
			sub.action(
				"slot_" + slotIndex,
				filter.getHoverName(),
				itemRenderer(iconStack),
				ctx -> sendEquip(box.getBlockPos(), slotIndex)
			);
		}
		sub.action(
			"deposit",
			CreateLang.translateDirect("toolbox.depositBox").withStyle(ChatFormatting.GOLD),
			iconRenderer(AllIcons.I_TOOLBOX),
			ctx -> {
				CatnipServices.NETWORK.sendToServer(new ToolboxDisposeAllPacket(box.getBlockPos()));
				ToolboxHandlerClient.COOLDOWN = 2;
			}
		);
	}

	private static void sendEquip(@Nullable BlockPos pos, int slot) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null)
			return;
		CatnipServices.NETWORK.sendToServer(new ToolboxEquipPacket(pos, slot, mc.player.getInventory().getSelectedSlot()));
		ToolboxHandlerClient.COOLDOWN = 2;
	}

	private static WheelEntryRenderer itemRenderer(ItemStack stack) {
		return (graphics, pose, w, h) -> graphics.item(stack, -8, -8);
	}

	private static WheelEntryRenderer iconRenderer(AllIcons icon) {
		return (graphics, pose, w, h) -> icon.render(graphics, -8, -8);
	}

	public enum State {
		SELECT_BOX, SELECT_ITEM, SELECT_ITEM_UNEQUIP, DETACH
	}

}
