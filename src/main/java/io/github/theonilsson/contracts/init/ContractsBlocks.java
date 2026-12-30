package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.register.Register;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.AmethystClusterBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import org.jetbrains.annotations.Nullable;

public class ContractsBlocks implements Register<Block> {

	public static final ContractsBlocks INSTANCE = new ContractsBlocks();

	public static final Block AETHER_CLUSTER = INSTANCE.register(Contracts.id("aether_cluster"), new AmethystClusterBlock(7, 3, AbstractBlock.Settings.copy(Blocks.AMETHYST_CLUSTER)), ItemGroup.DECORATIONS);
	public static final Block SMALL_AETHER_BUD = INSTANCE.register(Contracts.id("small_aether_bud"), new AmethystClusterBlock(3, 3,  AbstractBlock.Settings.copy(AETHER_CLUSTER)), ItemGroup.DECORATIONS);
	public static final Block MEDIUM_AETHER_BUD = INSTANCE.register(Contracts.id("medium_aether_bud"), new AmethystClusterBlock(4, 3, AbstractBlock.Settings.copy(AETHER_CLUSTER)), ItemGroup.DECORATIONS);
	public static final Block LARGE_AETHER_BUD = INSTANCE.register(Contracts.id("large_aether_bud"), new AmethystClusterBlock(5, 4, AbstractBlock.Settings.copy(AETHER_CLUSTER)), ItemGroup.DECORATIONS);

	private ContractsBlocks() {}

	public Block register(Identifier id, Block block, @Nullable ItemGroup group) {
		registerBlockItem(id, block, group);
		return Register.super.register(id, block);
	}

	private void registerBlockItem(Identifier id, Block block, @Nullable ItemGroup group) {
		Item.Settings settings = new Item.Settings();
		if (group != null) settings.group(group);
		ContractsItems.INSTANCE.register(id, new BlockItem(block, settings));
	}

	@Override
	public Registry<Block> registry() {
		return Registry.BLOCK;
	}
}
