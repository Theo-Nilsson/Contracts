package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.block.HeavyDoorBlock;
import io.github.theonilsson.contracts.component.world.AetherWardComponent;
import io.github.theonilsson.contracts.contract.AetherWard;
import io.github.theonilsson.contracts.init.ContractsBlocks;
import io.github.theonilsson.contracts.init.ContractsItems;
import net.minecraft.block.Blocks;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AetherCrystalItem extends Item {

	public AetherCrystalItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		BlockPos pos = context.getBlockPos();;
		ItemStack stack = context.getStack();
		if (context.getWorld().isClient()) return ActionResult.PASS;
		if (context.getPlayer() == null) return ActionResult.PASS;
		if (context.getWorld().getBlockState(pos).isOf(Blocks.SOUL_LANTERN)) {
			AetherWardComponent.KEY.get(context.getWorld()).setAetheredBlock(new AetherWard(pos, context.getPlayer().getUuid()));
			context.getStack().decrement(1);
			return ActionResult.SUCCESS;
		}
		if (context.getPlayer().isSneaking()) {
			if (context.getWorld().getBlockState(pos).getBlock() instanceof HeavyDoorBlock block) {
				Quality quality = Quality.deserialize(stack);
				Quality requiredQuality = block.getRequiredQuality();
				if (requiredQuality == null) return ActionResult.PASS;
				if (quality == null) return ActionResult.PASS;
				if (!quality.gte(requiredQuality)) return ActionResult.PASS;
				if (!context.getWorld().isClient()) {
					context.getWorld().breakBlock(pos, true, context.getPlayer());
					ItemScatterer.spawn(context.getWorld(), pos.getX(), pos.getY(), pos.getZ(), switch (quality) {
						case DULL -> new ItemStack(ContractsBlocks.DULL_HEAVY_DOOR);
						case REFINED -> new ItemStack(ContractsBlocks.REFINED_HEAVY_DOOR);
						case ROYAL -> new ItemStack(ContractsBlocks.ROYAL_HEAVY_DOOR);
					});
				}
				return ActionResult.SUCCESS;
			}
		}
		return ActionResult.PASS;
	}

	@Override
	public void appendStacks(ItemGroup group, DefaultedList<ItemStack> stacks) {
		if (isInGroup(group)) {
			ItemStack dull = new ItemStack(ContractsItems.AETHER_CRYSTAL);
			ItemStack refined = new ItemStack(ContractsItems.AETHER_CRYSTAL);
			ItemStack royal = new ItemStack(ContractsItems.AETHER_CRYSTAL);

			Quality.DULL.serialize(dull);
			Quality.REFINED.serialize(refined);
			Quality.ROYAL.serialize(royal);

			stacks.add(dull);
			stacks.add(refined);
			stacks.add(royal);
		}
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		Quality quality = Quality.deserialize(stack);
		if (quality == null) return;
		tooltip.add(Text.translatable("quality.contracts." + quality).formatted(quality.format()));
		super.appendTooltip(stack, world, tooltip, context);
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		Quality quality = Quality.deserialize(stack);
		return quality == Quality.ROYAL;
	}

	public enum Quality {
		DULL(0),
		REFINED(1),
		ROYAL(2);

		private final int order;

		Quality(int order) {
			this.order = order;
		}

		public boolean gte(Quality required) {
			return this.order >= required.order;
		}

		public Formatting format() {
			if (order == 1) return Formatting.LIGHT_PURPLE;
			if (order == 2) return Formatting.DARK_PURPLE;
			else return Formatting.DARK_GRAY;
		}

		@Override
		public String toString() {
			return name().toLowerCase();
		}

		public static Quality fromString(String name) {
			return valueOf(name.toUpperCase());
		}

		public void serialize(ItemStack itemStack) {
			itemStack.getOrCreateNbt().putString("quality", toString());
		}

		public static @Nullable Quality deserialize(ItemStack itemStack) {
			NbtCompound nbt = itemStack.getNbt();
			if (nbt == null) return null;

			String quality = nbt.getString("quality");
			if (quality == null) return null;

			return Quality.fromString(quality);
		}
	}
}
