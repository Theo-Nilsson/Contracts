package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.enchantment.ThrowableEnchantment;
import io.github.theonilsson.contracts.registry.Register;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.registry.Registry;

public class ContractsEnchantments implements Register<Enchantment> {

	public static final ContractsEnchantments INSTANCE = new ContractsEnchantments();

	public static final Enchantment THROWABLE = INSTANCE.register(Contracts.id("throwable"), new ThrowableEnchantment(Enchantment.Rarity.RARE, EnchantmentTarget.WEAPON, new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}));

	private ContractsEnchantments() {}

	@Override
	public Registry<Enchantment> registry() {
		return Registry.ENCHANTMENT;
	}

	public void init() {
		Contracts.LOGGER.info("Registering enchantments for {}", Contracts.MOD_ID);
	}
}
