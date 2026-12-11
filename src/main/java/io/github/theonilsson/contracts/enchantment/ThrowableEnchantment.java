package io.github.theonilsson.contracts.enchantment;

import io.github.theonilsson.contracts.init.ContractsItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class ThrowableEnchantment extends Enchantment {

	public ThrowableEnchantment(Rarity weight, EnchantmentTarget type, EquipmentSlot[] slotTypes) {
		super(weight, type, slotTypes);
	}

	@Override
	public boolean isAcceptableItem(ItemStack stack) {
		return stack.isOf(ContractsItems.BRUTUS);
	}
}
