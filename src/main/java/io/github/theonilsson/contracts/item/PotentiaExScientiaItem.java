package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import vazkii.patchouli.api.PatchouliAPI;

public class PotentiaExScientiaItem extends Item {

	public PotentiaExScientiaItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(user);
		ItemStack stack = user.getStackInHand(hand);
		NbtCompound tag = stack.getOrCreateNbt();
		if (!tag.getBoolean("used")) {
			comp.setScientist(true);
			user.sendMessage(Text.translatable("item.contracts.potentia_ex_scientia.msg"), true);
			stack.getOrCreateNbt().putBoolean("used", true);
			return TypedActionResult.success(stack);
		}
		if (world.isClient()) {
			PatchouliAPI.get().openBookGUI(Contracts.id("potentia_ex_scientia"));
		}
		return TypedActionResult.success(stack);
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return true;
	}
}
