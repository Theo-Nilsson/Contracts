package io.github.theonilsson.contracts.component.entity;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

public class SoulboundComponentImpl implements SoulboundComponent {

	private ItemStack stack = ItemStack.EMPTY;

	public SoulboundComponentImpl(PlayerEntity player) {}

	@Override
	public void setStack(ItemStack stack) {
		this.stack = stack;
	}

	@Override
	public ItemStack getStack() {
		return stack;
	}

	@Override
	public void readFromNbt(NbtCompound tag) {
		this.stack = ItemStack.fromNbt(tag.getCompound("stack"));
	}

	@Override
	public void writeToNbt(NbtCompound tag) {
		tag.put("stack", this.stack.writeNbt(new NbtCompound()));
	}
}
