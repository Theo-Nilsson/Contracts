package io.github.theonilsson.contracts.recipe;

import io.github.theonilsson.contracts.component.item.ContractComponent;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.item.ContractedFood;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class FoodContractRecipe extends SpecialCraftingRecipe {

	public static final RecipeSerializer<FoodContractRecipe> SERIALIZER =
		RecipeSerializer.register("contracts:food_contract", new SpecialRecipeSerializer<>(FoodContractRecipe::new));

	public static void init() {}

	public FoodContractRecipe(Identifier id) {
		super(id);
	}

	@Override
	public boolean matches(CraftingInventory inventory, World world) {
		int foodCount = 0;
		int contractCount = 0;
		for (int j = 0; j < inventory.size(); ++j) {
			ItemStack stack = inventory.getStack(j);
			if (stack.isFood() && stack.getCount() == 1) foodCount++;
			if (stack.isOf(ContractsItems.CONTRACT)) {
				ContractComponent comp = ContractComponent.KEY.get(stack);
				if ((comp.getHolderUUID() != null) && (comp.getSignerUUID() == null)) contractCount++;
			}
		}
		return foodCount == 1 && contractCount == 1;
	}

	@Override
	public ItemStack craft(CraftingInventory inventory) {
		ItemStack food = ItemStack.EMPTY;
		ItemStack contract = ItemStack.EMPTY;

		for (int i = 0; i < inventory.size(); ++i) {
			ItemStack stack = inventory.getStack(i);
			if (stack.isFood() && stack.getCount() == 1) {
				food = stack;
			} else if (stack.isOf(ContractsItems.CONTRACT)) {
				ContractComponent comp = ContractComponent.KEY.get(stack);
				if (comp.getHolderUUID() != null && comp.getSignerUUID() == null) {
					contract = stack;
				}
			}
		}

		if (food.isEmpty() || contract.isEmpty()) {
			return ItemStack.EMPTY;
		}

		ItemStack result = food.copy();
		ContractedFood.setContract(result, contract);
		return result;
	}

	@Override
	public boolean fits(int width, int height) {
		return width * height >= 2;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return SERIALIZER;
	}
}
