
package io.github.theonilsson.contracts.item;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class ContractedFood {

	private static final String CONTRACT_KEY = "FoodContract";

	public static boolean hasContract(ItemStack food) {
		return food.getSubNbt(CONTRACT_KEY) != null;
	}

	public static void setContract(
		ItemStack food,
		ItemStack contract
	) {
		food.setSubNbt(
			CONTRACT_KEY,
			contract.writeNbt(new NbtCompound())
		);
	}

	public static ItemStack getContract(ItemStack food) {
		NbtCompound nbt = food.getSubNbt(CONTRACT_KEY);

		if (nbt == null) {
			return ItemStack.EMPTY;
		}

		return ItemStack.fromNbt(nbt);
	}

	public static void removeContract(ItemStack food) {
		food.removeSubNbt(CONTRACT_KEY);
	}
}
