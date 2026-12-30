package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.api.SoulContractBehavior;
import io.github.theonilsson.contracts.init.ContractsEffects;
import io.github.theonilsson.contracts.init.ContractsTags;
import net.minecraft.block.Blocks;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class SoulContract extends Item {

	public SoulContract(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		if (!user.isSneaking()) return TypedActionResult.fail(user.getStackInHand(hand));
		ItemStack stack = user.getStackInHand(hand);
		if (!stack.getOrCreateNbt().contains("pos")) return TypedActionResult.fail(stack);
		if (user.hasStatusEffect(ContractsEffects.SEVERANCE)) {
			user.sendMessage(Text.translatable("error.contracts.teleport"), true);
			return TypedActionResult.fail(stack);
		}
		if (!world.isClient()) {
			BlockPos pos = BlockPos.fromLong(stack.getOrCreateSubNbt("pos").getLong("blockPos"));
			((ServerPlayerEntity) user).teleport(
				Objects.requireNonNull(world.getServer()).getWorld(RegistryKey.of(Registry.WORLD_KEY, new Identifier(stack.getOrCreateSubNbt("pos").getString("dimension")))),
				pos.getX() + 0.5,
				pos.getY() + 1,
				pos.getZ() + 0.5,
				user.getYaw(),
				user.getPitch()
			);
			stack.decrement(1);
		}
		return TypedActionResult.success(ItemStack.EMPTY);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		if (context.getWorld().getBlockState(context.getBlockPos()).isOf(Blocks.LODESTONE)) {
			context.getStack().getOrCreateSubNbt("pos").putLong("blockPos", context.getBlockPos().asLong());
			context.getStack().getOrCreateSubNbt("pos").putString("dimension", context.getWorld().getRegistryKey().getValue().toString());
			return ActionResult.SUCCESS;
		}
		return super.useOnBlock(context);
	}

	@Override
	public boolean onClickedOnOther(ItemStack thisStack, Slot otherSlot, ClickType clickType, PlayerEntity player) {
		if (clickType != ClickType.RIGHT) return false;
		if (thisStack.getOrCreateNbt().contains("pos")) return false;

		ItemStack other = otherSlot.getStack();
		if (other.isEmpty()) return false;

		if (SoulContractBehavior.tryApply(thisStack, otherSlot, player)) return true;

		if (other.isIn(ContractsTags.ItemTags.NO_SOULBOUND)) return false;
		other.getOrCreateNbt().putBoolean("soulbound", true);
		thisStack.decrement(1);
		return true;
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return true;
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		if (stack.getOrCreateNbt().contains("pos")) tooltip.add(Text.literal("Bound to a Lodestone").formatted(Formatting.DARK_GRAY));
		tooltip.add(Text.literal("Soul").formatted(Formatting.AQUA));
		super.appendTooltip(stack, world, tooltip, context);
	}
}
