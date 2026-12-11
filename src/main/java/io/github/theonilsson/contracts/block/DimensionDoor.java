package io.github.theonilsson.contracts.block;

import io.github.theonilsson.contracts.entity.AirshipEntity;
import io.github.theonilsson.contracts.item.AetherCrystalItem;
import io.github.theonilsson.contracts.world.AirshipSavedData;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.UUID;

public class DimensionDoor extends DoorBlock {

	public DimensionDoor(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
		if (world.isClient()) return ActionResult.SUCCESS;
		ItemStack stack = player.getStackInHand(hand);
		AetherCrystalItem.Quality quality = AetherCrystalItem.Quality.deserialize(stack);
		if (quality == null) return ActionResult.FAIL;
		if (!quality.gte(AetherCrystalItem.Quality.ROYAL)) return ActionResult.FAIL;

		ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
		ServerWorld overworld = serverPlayer.getServer().getWorld(World.OVERWORLD);
		if (overworld == null) {
			return ActionResult.FAIL;
		}

		AirshipSavedData data = AirshipSavedData.get(overworld);
		UUID airshipUuid = data.getAirshipUuid();
		BlockPos shipPos = data.getLastKnownPos();

		if (airshipUuid == null || shipPos == null) {
			return ActionResult.FAIL;
		}

		overworld.getChunk(shipPos);

		Entity entity = overworld.getEntity(airshipUuid);
		if (!(entity instanceof AirshipEntity airship)) {
			return ActionResult.FAIL;
		}

		serverPlayer.teleport(
			overworld,
			airship.getX(),
			airship.getY(),
			airship.getZ(),
			airship.getYaw(),
			serverPlayer.getPitch()
		);

		serverPlayer.startRiding(airship, true);

		return super.onUse(state, world, pos, player, hand, hit);
	}
}
