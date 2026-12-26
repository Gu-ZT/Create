package com.simibubi.create.content.equipment.blueprint;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.logistics.filter.AttributeFilterWhitelistMode;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute.ItemAttributeEntry;
import com.simibubi.create.content.logistics.item.filter.attribute.attributes.InTagAttribute;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class BlueprintItem extends Item {

	public BlueprintItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Direction face = ctx.getClickedFace();
		Player player = ctx.getPlayer();
		ItemStack stack = ctx.getItemInHand();
		BlockPos pos = ctx.getClickedPos()
			.relative(face);

		if (player != null && !player.mayUseItemAt(pos, face, stack))
			return InteractionResult.FAIL;

		Level world = ctx.getLevel();
		HangingEntity hangingentity = new BlueprintEntity(world, pos, face, face.getAxis()
			.isHorizontal() ? Direction.DOWN : ctx.getHorizontalDirection());
		TypedEntityData<EntityType<?>> entityData = stack.get(DataComponents.ENTITY_DATA);

		if (entityData != null)
			EntityType.updateCustomEntityTag(world, player, hangingentity, entityData);
		if (!hangingentity.survives())
			return InteractionResult.CONSUME;
		if (!world.isClientSide()) {
			hangingentity.playPlacementSound();
			world.addFreshEntity(hangingentity);
		}

		stack.shrink(1);
		return InteractionResult.SUCCESS;
	}

	public static void assignCompleteRecipe(Level level, ItemStacksResourceHandler inv, Recipe<?> recipe) {
		for (int i = 0; i < 9; i++)
			BlueprintEntity.setSlotStack(inv, i, ItemStack.EMPTY);
		BlueprintEntity.setSlotStack(inv, 9, getResultStack(recipe));

		if (recipe instanceof ShapedRecipe shapedRecipe) {
			List<Optional<Ingredient>> ingredients = shapedRecipe.getIngredients();
			for (int row = 0; row < shapedRecipe.getHeight(); row++)
				for (int col = 0; col < shapedRecipe.getWidth(); col++) {
					Optional<Ingredient> opt = ingredients.get(row * shapedRecipe.getWidth() + col);
					BlueprintEntity.setSlotStack(inv, row * 3 + col,
						opt.map(BlueprintItem::convertIngredientToFilter).orElse(ItemStack.EMPTY));
				}
		} else {
			List<Ingredient> ingredients = recipe.placementInfo().ingredients();
			for (int i = 0; i < Math.min(9, ingredients.size()); i++)
				BlueprintEntity.setSlotStack(inv, i, convertIngredientToFilter(ingredients.get(i)));
		}
	}

	private static ItemStack getResultStack(Recipe<?> recipe) {
		if (recipe instanceof ShapelessRecipe shapeless)
			return shapeless.result().create();
		for (RecipeDisplay display : recipe.display()) {
			SlotDisplay result = display.result();
			if (result instanceof SlotDisplay.ItemStackSlotDisplay stackDisplay)
				return stackDisplay.stack().create();
			if (result instanceof SlotDisplay.ItemSlotDisplay itemDisplay)
				return new ItemStack(itemDisplay.item());
		}
		return ItemStack.EMPTY;
	}

	private static ItemStack convertIngredientToFilter(Ingredient ingredient) {
		if (ingredient.isEmpty())
			return ItemStack.EMPTY;

		if (ingredient.getCustomIngredient() instanceof CompoundIngredient compound) {
			List<ItemStack> stacks = new ArrayList<>();
			for (Ingredient child : compound.children()) {
				if (stacks.size() >= 18)
					break;
				ItemStack childFilter = convertIngredientToFilter(child);
				if (!childFilter.isEmpty())
					stacks.add(childFilter);
			}
			if (stacks.isEmpty())
				return ItemStack.EMPTY;
			if (stacks.size() == 1)
				return stacks.getFirst();
			ItemStack result = AllItems.FILTER.asStack();
			result.set(AllDataComponents.FILTER_ITEMS, ItemContainerContents.fromItems(stacks));
			result.set(AllDataComponents.FILTER_ITEMS_RESPECT_NBT, true);
			return result;
		}

		HolderSet<Item> values = ingredient.getValues();
		Optional<TagKey<Item>> tagOpt = values.unwrapKey();
		if (tagOpt.isPresent()) {
			ItemStack filterItem = AllItems.ATTRIBUTE_FILTER.asStack();
			filterItem.set(AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE, AttributeFilterWhitelistMode.WHITELIST_DISJ);
			List<ItemAttributeEntry> attributes = new ArrayList<>();
			ItemAttribute at = new InTagAttribute(tagOpt.get());
			attributes.add(new ItemAttribute.ItemAttributeEntry(at, false));
			filterItem.set(AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES, attributes);
			return filterItem;
		}

		List<ItemStack> stacks = new ArrayList<>();
		for (Holder<Item> holder : values) {
			if (stacks.size() >= 18)
				break;
			stacks.add(new ItemStack(holder));
		}
		if (stacks.isEmpty())
			return ItemStack.EMPTY;
		if (stacks.size() == 1)
			return stacks.getFirst();

		ItemStack result = AllItems.FILTER.asStack();
		result.set(AllDataComponents.FILTER_ITEMS, ItemContainerContents.fromItems(stacks));
		return result;
	}

}
