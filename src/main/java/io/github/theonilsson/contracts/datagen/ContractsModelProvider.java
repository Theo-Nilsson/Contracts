package io.github.theonilsson.contracts.datagen;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.init.ContractsBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.block.Block;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.data.client.ItemModelGenerator;
import net.minecraft.data.client.model.*;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

public class ContractsModelProvider extends FabricModelProvider {

	public ContractsModelProvider(FabricDataGenerator dataGenerator) {
		super(dataGenerator);
	}

	@Override
	public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {
		blockStateModelGenerator.registerDoor(ContractsBlocks.HEAVY_DOOR);
		registerHeavyDoorBlock(blockStateModelGenerator, ContractsBlocks.DIMENSION_DOOR);
		registerHeavyDoorBlock(blockStateModelGenerator, ContractsBlocks.DULL_HEAVY_DOOR);
		registerHeavyDoorBlock(blockStateModelGenerator, ContractsBlocks.REFINED_HEAVY_DOOR);
		registerHeavyDoorBlock(blockStateModelGenerator, ContractsBlocks.ROYAL_HEAVY_DOOR);
		registerBlockstateOnly(blockStateModelGenerator, ContractsBlocks.AETHER_CORE, Contracts.id("block/aether_core"));
		registerBlockstateOnly(blockStateModelGenerator, ContractsBlocks.HEAVY_CORE, new Identifier("block/heavy_core"));
		blockStateModelGenerator.registerParentedItemModel(ContractsBlocks.HEAVY_CORE, new Identifier("block/heavy_core"));
		blockStateModelGenerator.registerSimpleCubeAll(ContractsBlocks.POLISHED_CALCITE);
		blockStateModelGenerator.registerSimpleCubeAll(ContractsBlocks.POLISHED_CALCITE_BRICKS);
		blockStateModelGenerator.registerAmethyst(ContractsBlocks.SMALL_AETHER_BUD);
		blockStateModelGenerator.registerAmethyst(ContractsBlocks.MEDIUM_AETHER_BUD);
		blockStateModelGenerator.registerAmethyst(ContractsBlocks.LARGE_AETHER_BUD);
		blockStateModelGenerator.registerAmethyst(ContractsBlocks.AETHER_CLUSTER);
		blockStateModelGenerator.registerParentedItemModel(
			ContractsBlocks.SMALL_AETHER_BUD, Contracts.id("block/small_aether_bud"));
		blockStateModelGenerator.registerParentedItemModel(
			ContractsBlocks.MEDIUM_AETHER_BUD, Contracts.id("block/medium_aether_bud"));
		blockStateModelGenerator.registerParentedItemModel(
			ContractsBlocks.LARGE_AETHER_BUD, Contracts.id("block/large_aether_bud"));
		blockStateModelGenerator.registerParentedItemModel(
			ContractsBlocks.AETHER_CLUSTER, Contracts.id("block/aether_cluster"));
		blockStateModelGenerator.blockStateCollector.accept(
			BlockStateModelGenerator.createStairsBlockState(
				ContractsBlocks.THRONE,
				new Identifier("block/sandstone_stairs_inner"),
				new Identifier("block/sandstone_stairs"),
				new Identifier("block/sandstone_stairs_outer")
			)
		);
		blockStateModelGenerator.registerParentedItemModel(
			ContractsBlocks.THRONE,
			new Identifier("block/sandstone_stairs")
		);
	}

	@Override
	public void generateItemModels(ItemModelGenerator itemModelGenerator) {
	}

	public void registerHeavyDoorBlock(BlockStateModelGenerator gen, Block door) {
		Texture textures = Texture.topBottom(
			Contracts.id("block/heavy_door_top"),
			Contracts.id("block/heavy_door_bottom")
		);

		Identifier bottomLeft      = Models.DOOR_BOTTOM_LEFT.upload(door, textures, gen.modelCollector);
		Identifier bottomLeftOpen  = Models.DOOR_BOTTOM_LEFT_OPEN.upload(door, textures, gen.modelCollector);
		Identifier bottomRight     = Models.DOOR_BOTTOM_RIGHT.upload(door, textures, gen.modelCollector);
		Identifier bottomRightOpen = Models.DOOR_BOTTOM_RIGHT_OPEN.upload(door, textures, gen.modelCollector);
		Identifier topLeft         = Models.DOOR_TOP_LEFT.upload(door, textures, gen.modelCollector);
		Identifier topLeftOpen     = Models.DOOR_TOP_LEFT_OPEN.upload(door, textures, gen.modelCollector);
		Identifier topRight        = Models.DOOR_TOP_RIGHT.upload(door, textures, gen.modelCollector);
		Identifier topRightOpen    = Models.DOOR_TOP_RIGHT_OPEN.upload(door, textures, gen.modelCollector);

		BlockStateVariantMap.QuadrupleProperty<Direction, DoubleBlockHalf, DoorHinge, Boolean> map =
			BlockStateVariantMap.create(
				Properties.HORIZONTAL_FACING,
				Properties.DOUBLE_BLOCK_HALF,
				Properties.DOOR_HINGE,
				Properties.OPEN
			);

		Direction[] facings = {Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH};

		for (int i = 0; i < 4; i++) {
			Direction f = facings[i];
			VariantSettings.Rotation closed    = rot(i);
			VariantSettings.Rotation leftOpen  = rot(i + 1);
			VariantSettings.Rotation rightOpen = rot(i + 3);

			map.register(f, DoubleBlockHalf.LOWER, DoorHinge.LEFT,  false, variant(bottomLeft, closed));
			map.register(f, DoubleBlockHalf.LOWER, DoorHinge.RIGHT, false, variant(bottomRight, closed));
			map.register(f, DoubleBlockHalf.LOWER, DoorHinge.LEFT,  true,  variant(bottomLeftOpen, leftOpen));
			map.register(f, DoubleBlockHalf.LOWER, DoorHinge.RIGHT, true,  variant(bottomRightOpen, rightOpen));

			map.register(f, DoubleBlockHalf.UPPER, DoorHinge.LEFT,  false, variant(topLeft, closed));
			map.register(f, DoubleBlockHalf.UPPER, DoorHinge.RIGHT, false, variant(topRight, closed));
			map.register(f, DoubleBlockHalf.UPPER, DoorHinge.LEFT,  true,  variant(topLeftOpen, leftOpen));
			map.register(f, DoubleBlockHalf.UPPER, DoorHinge.RIGHT, true,  variant(topRightOpen, rightOpen));
		}

		gen.blockStateCollector.accept(VariantsBlockStateSupplier.create(door).coordinate(map));

		Models.GENERATED.upload(
			ModelIds.getItemModelId(door.asItem()),
			Texture.layer0(Contracts.id("item/heavy_door")),
			gen.modelCollector
		);
	}

	private static VariantSettings.Rotation rot(int quarterTurns) {
		return VariantSettings.Rotation.values()[quarterTurns % 4];
	}

	private static BlockStateVariant variant(Identifier model, VariantSettings.Rotation rotation) {
		return BlockStateVariant.create()
			.put(VariantSettings.MODEL, model)
			.put(VariantSettings.Y, rotation);
	}

	public void registerBlockstateOnly(BlockStateModelGenerator gen, Block block, Identifier model) {
		gen.blockStateCollector.accept(
			VariantsBlockStateSupplier.create(
				block,
				BlockStateVariant.create().put(VariantSettings.MODEL, model)
			)
		);
	}
}
