package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.component.world.AetherWardComponent;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AetherCrystalItem extends Item {

	public AetherCrystalItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		BlockPos pos = context.getBlockPos();
		World world = context.getWorld();
		AetherWardComponent ward = AetherWardComponent.KEY.get(world);
		if (world.getBlockState(pos).isOf(Blocks.SOUL_LANTERN)) {
			ward.setWardAt(pos);
			context.getStack().decrement(1);
			return ActionResult.SUCCESS;
		}
		return super.useOnBlock(context);
	}
}
