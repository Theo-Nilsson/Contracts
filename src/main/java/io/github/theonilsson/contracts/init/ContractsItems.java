package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.item.*;
import io.github.theonilsson.contracts.registry.Register;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ToolMaterials;
import net.minecraft.util.Rarity;
import net.minecraft.util.registry.Registry;

public class ContractsItems implements Register<Item> {

	public static final ContractsItems INSTANCE = new ContractsItems();

	public static final FoodComponent AMBROSIA_FOOD = new FoodComponent.Builder().hunger(6).saturationModifier(0.6f).snack().alwaysEdible()
		.statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 300, 0, false, false), 1)
		.statusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 1200, 0, false, false), 1)
		.statusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 0, false, false), 1)
		.build();

	public static final Item AETHER_CRYSTAL = INSTANCE.register("aether_crystal", new AetherCrystalItem(new Item.Settings().group(ItemGroup.MISC)));
	public static final Item AMBROSIA = INSTANCE.register("ambrosia", new Item(new Item.Settings().group(ItemGroup.FOOD).food(AMBROSIA_FOOD)));
	public static final Item LARPROSIA = INSTANCE.register("larprosia", new LarprosiaItem(new Item.Settings().group(ItemGroup.FOOD).food(new FoodComponent.Builder().build())));
	public static final Item BRUTUS = INSTANCE.register("brutus", new BrutusDaggerItem(ToolMaterials.NETHERITE, 1, -1.6f, new Item.Settings().maxCount(1).group(ItemGroup.COMBAT).rarity(Rarity.UNCOMMON).fireproof()));
	public static final Item CLOAK = INSTANCE.register("cloak", new CloakItem(new Item.Settings().maxCount(1)));
	public static final Item CONTRACT = INSTANCE.register("contract", new ContractItem(new Item.Settings().maxCount(1).group(ItemGroup.TOOLS)));
	public static final Item ELSEWHERE_SWORD = INSTANCE.register("elsewhere_sword", new ElsewhereSwordItem(ToolMaterials.NETHERITE, new Item.Settings().maxCount(1).group(ItemGroup.COMBAT).rarity(Rarity.UNCOMMON).fireproof()));
	public static final Item POTENTIA_EX_SCIENTIA = INSTANCE.register("potentia_ex_scientia", new PotentiaExScientiaItem(new Item.Settings().maxCount(1).group(ItemGroup.TOOLS).rarity(Rarity.UNCOMMON).fireproof()));
	public static final Item RITUAL_DAGGER = INSTANCE.register("ritual_dagger", new RitualDaggerItem(ToolMaterials.NETHERITE, new Item.Settings().maxCount(1).group(ItemGroup.COMBAT).rarity(Rarity.UNCOMMON).fireproof()));
	public static final Item SOUL = INSTANCE.register("soul", new SoulItem(new Item.Settings().maxCount(1).group(ItemGroup.MISC)));
	public static final Item SOUL_CATCHER = INSTANCE.register("soul_catcher", new SoulCatcherItem(new Item.Settings().maxCount(1).group(ItemGroup.TOOLS).fireproof()));
	public static final Item SOUL_CONTRACT = INSTANCE.register("soul_contract", new SoulContractItem(new Item.Settings().maxCount(1).group(ItemGroup.TOOLS)));
	public static final Item SYRINGE = INSTANCE.register("syringe", new SyringeItem(new Item.Settings().group(ItemGroup.MISC)));
	public static final Item SYRINGE_GUN = INSTANCE.register("syringe_gun", new SyringeGunItem(new Item.Settings().maxCount(1).group(ItemGroup.COMBAT).rarity(Rarity.UNCOMMON).fireproof()));

	private ContractsItems() {}

	@Override
	public Registry<Item> registry() {
		return Registry.ITEM;
	}

	public void init() {
		Contracts.LOGGER.info("Registering items for {}", Contracts.MOD_ID);
	}
}
