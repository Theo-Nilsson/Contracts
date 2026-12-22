package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.block.AetherCoreBlock;
import io.github.theonilsson.contracts.block.DimensionDoor;
import io.github.theonilsson.contracts.block.HeavyDoorBlock;
import io.github.theonilsson.contracts.block.ThroneBlock;
import io.github.theonilsson.contracts.item.AetherCrystalItem;
import io.github.theonilsson.contracts.registry.Register;
import net.minecraft.block.*;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

import javax.annotation.Nullable;

public class ContractsBlocks implements Register<Block> {

	public static final ContractsBlocks INSTANCE = new ContractsBlocks();

	public static final Block AETHER_CORE = INSTANCE.register(Contracts.id("aether_core"), new AetherCoreBlock(AbstractBlock.Settings.of(Material.AMETHYST).nonOpaque().luminance(value -> 15)), ItemGroup.MISC);
	public static final Block HEAVY_CORE = INSTANCE.register(new Identifier("heavy_core"), new Block(AbstractBlock.Settings.of(Material.METAL).nonOpaque()), null);
	public static final Block DIMENSION_DOOR = INSTANCE.register(Contracts.id("dimension_door"), new DimensionDoor(AbstractBlock.Settings.of(Material.AMETHYST).strength(-1.0F, 3600000.0F)), ItemGroup.REDSTONE);
	public static final Block HEAVY_DOOR = INSTANCE.register(Contracts.id("heavy_door"), new HeavyDoorBlock(AbstractBlock.Settings.of(Material.AMETHYST), null), ItemGroup.REDSTONE);
	public static final Block DULL_HEAVY_DOOR = INSTANCE.register(Contracts.id("heavy_door_dull"), new HeavyDoorBlock(AbstractBlock.Settings.of(Material.AMETHYST).strength(-1.0F, 3600000.0F), AetherCrystalItem.Quality.DULL), ItemGroup.REDSTONE);
	public static final Block REFINED_HEAVY_DOOR = INSTANCE.register(Contracts.id("heavy_door_refined"), new HeavyDoorBlock(AbstractBlock.Settings.of(Material.AMETHYST).strength(-1.0F, 3600000.0F), AetherCrystalItem.Quality.REFINED), ItemGroup.REDSTONE);
	public static final Block ROYAL_HEAVY_DOOR = INSTANCE.register(Contracts.id("heavy_door_royal"), new HeavyDoorBlock(AbstractBlock.Settings.of(Material.AMETHYST).strength(-1.0F, 3600000.0F), AetherCrystalItem.Quality.ROYAL), ItemGroup.REDSTONE);
	public static final Block THRONE = INSTANCE.register(Contracts.id("throne"), new ThroneBlock(AbstractBlock.Settings.of(Material.STONE).strength(-1.0f, 3600000.0F)), ItemGroup.DECORATIONS);

	public static final Block POLISHED_CALCITE = INSTANCE.register(Contracts.id("polished_calcite"), new Block(AbstractBlock.Settings.copy(Blocks.CALCITE)), ItemGroup.BUILDING_BLOCKS);
	public static final Block POLISHED_CALCITE_BRICKS = INSTANCE.register(Contracts.id("polished_calcite_bricks"), new Block(AbstractBlock.Settings.copy(Blocks.CALCITE)), ItemGroup.BUILDING_BLOCKS);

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

	public void init() {
		Contracts.LOGGER.info("Registering blocks for {}", Contracts.MOD_ID);
	}
}
