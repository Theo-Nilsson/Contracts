package io.github.theonilsson.contracts.datagen;

import io.github.theonilsson.contracts.init.ContractsBlocks;
import io.github.theonilsson.contracts.init.ContractsItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.ApplyBonusLootFunction;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;

public class ContractsBlockLootTableProvider extends FabricBlockLootTableProvider {

	protected ContractsBlockLootTableProvider(FabricDataGenerator dataGenerator) {
		super(dataGenerator);
	}

	@Override
	protected void generateBlockLootTables() {
		this.addDrop(ContractsBlocks.AETHER_CLUSTER, (block) -> dropsWithSilkTouch(block, ItemEntry.builder(ContractsItems.AETHER_CRYSTAL).apply(SetCountLootFunction.builder(ConstantLootNumberProvider.create(4))).apply(ApplyBonusLootFunction.oreDrops(Enchantments.FORTUNE))));
		this.addDropWithSilkTouch(ContractsBlocks.SMALL_AETHER_BUD);
		this.addDropWithSilkTouch(ContractsBlocks.MEDIUM_AETHER_BUD);
		this.addDropWithSilkTouch(ContractsBlocks.LARGE_AETHER_BUD);
		this.addDropWithSilkTouch(Blocks.BUDDING_AMETHYST);
	}
}
