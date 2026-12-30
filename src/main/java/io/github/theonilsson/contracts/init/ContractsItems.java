package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.item.AetherCrystalItem;
import io.github.theonilsson.contracts.item.ContractItem;
import io.github.theonilsson.contracts.item.SoulContract;
import io.github.theonilsson.contracts.register.Register;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.registry.Registry;
import org.quiltmc.qsl.item.setting.api.QuiltItemSettings;

public class ContractsItems implements Register<Item> {

	public static final ContractsItems INSTANCE = new ContractsItems();

	public static final Item AETHER_CRYSTAL = INSTANCE.register(Contracts.id("aether_crystal"), new AetherCrystalItem(new Item.Settings().group(ItemGroup.MATERIALS)));
	public static final Item CONTRACT = INSTANCE.register(Contracts.id("contract"), new ContractItem(new Item.Settings().maxCount(1).group(ItemGroup.TOOLS)));
	public static final Item SOUL_CONTRACT = INSTANCE.register(Contracts.id("soul_contract"), new SoulContract(new Item.Settings().maxCount(1).group(ItemGroup.TOOLS)));
	public static final Item STAMP = INSTANCE.register(Contracts.id("stamp"), new Item(new QuiltItemSettings().maxCount(1).group(ItemGroup.TOOLS).recipeRemainder((original, recipe) -> original.copy())));

	private ContractsItems() {}

	@Override
	public Registry<Item> registry() {
		return Registry.ITEM;
	}
}
