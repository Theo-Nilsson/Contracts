package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.init.ContractsBlocks;
import net.minecraft.block.AmethystClusterBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BuddingAmethystBlock;
import net.minecraft.fluid.Fluids;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.random.RandomGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BuddingAmethystBlock.class)
public abstract class BuddingAmethystBlockMixin {

	@Unique
	private static final int AETHER_GROWTH_HEIGHT = 128;
	@Unique private static final Direction[] DIRECTIONS = Direction.values();

	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
	private void contracts$growAetherBuds(BlockState state, ServerWorld world, BlockPos pos, RandomGenerator random, CallbackInfo ci) {
		if (pos.getY() < AETHER_GROWTH_HEIGHT) {
			return;
		}

		if (random.nextInt(5) == 0) {
			Direction direction = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
			BlockPos budPos = pos.offset(direction);
			BlockState budState = world.getBlockState(budPos);
			Block bud = null;

			if (BuddingAmethystBlock.canGrowIn(budState)) {
				bud = ContractsBlocks.SMALL_AETHER_BUD;
			} else if (budState.isOf(ContractsBlocks.SMALL_AETHER_BUD) && budState.get(AmethystClusterBlock.FACING) == direction) {
				bud = ContractsBlocks.MEDIUM_AETHER_BUD;
			} else if (budState.isOf(ContractsBlocks.MEDIUM_AETHER_BUD) && budState.get(AmethystClusterBlock.FACING) == direction) {
				bud = ContractsBlocks.LARGE_AETHER_BUD;
			} else if (budState.isOf(ContractsBlocks.LARGE_AETHER_BUD) && budState.get(AmethystClusterBlock.FACING) == direction) {
				bud = ContractsBlocks.AETHER_CLUSTER;
			}

			if (bud != null) {
				BlockState newState = bud.getDefaultState()
					.with(AmethystClusterBlock.FACING, direction)
					.with(AmethystClusterBlock.WATERLOGGED, budState.getFluidState().getFluid() == Fluids.WATER);
				world.setBlockState(budPos, newState);
			}
		}

		ci.cancel();
	}
}
