package io.github.theonilsson.contracts.block;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.init.ContractsBlocks;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.item.AetherCrystalItem;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

import javax.annotation.Nullable;

public class HeavyDoorBlock extends DoorBlock {

	private final @Nullable AetherCrystalItem.Quality requiredQuality;

	public HeavyDoorBlock(Settings settings, @Nullable AetherCrystalItem.Quality requiredQuality) {
		super(settings);
		this.requiredQuality = requiredQuality;
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		ItemStack stack = player.getStackInHand(hand);
		AetherCrystalItem.Quality quality = AetherCrystalItem.Quality.deserialize(stack);
		if (requiredQuality == null) {
			if (stack.isOf(ContractsItems.AETHER_CRYSTAL) && quality != null) {
				ItemStack toDrop = switch (quality) {
					case DULL -> new ItemStack(ContractsBlocks.DULL_HEAVY_DOOR);
					case REFINED -> new ItemStack(ContractsBlocks.REFINED_HEAVY_DOOR);
					case ROYAL -> new ItemStack(ContractsBlocks.ROYAL_HEAVY_DOOR);
				};
				ItemScatterer.spawn(world, pos.getX(), pos.getY(), pos.getZ(), toDrop);
				world.breakBlock(pos, false);
				return ActionResult.SUCCESS;
			}
			toggleOpenState(state, pos, world, player);
			return ActionResult.SUCCESS;
		}
		if (quality == null) {
			return ActionResult.FAIL;
		}
		if (!quality.gte(requiredQuality)) {
			return ActionResult.FAIL;
		}
		toggleOpenState(state, pos, world, player);
		return ActionResult.SUCCESS;
	}

	private void toggleOpenState(BlockState state, BlockPos pos, World world, PlayerEntity player) {
		state = state.cycle(OPEN);
		world.setBlockState(pos, state, 10);
		world.syncWorldEvent(player, state.get(OPEN) ? 1005 : 1011, pos, 0);
		world.emitGameEvent(player, this.isOpen(state) ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
	}

	public AetherCrystalItem.Quality getRequiredQuality() {
		return requiredQuality;
	}
}
