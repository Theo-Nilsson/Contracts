package io.github.theonilsson.contracts.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.DyeableItem;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.util.ClickType;

public class CloakItem extends AbstractCloakItem implements DyeableItem {

	public CloakItem(Settings settings) {
		super(settings);
	}

	@Override
	public int getColor(ItemStack stack) {
		var display = stack.getSubNbt("display");
		return display != null && display.contains("color", 99)
			? display.getInt("color")
			: 0x68422a;
	}

	public static boolean isUp(ItemStack stack) {
		return stack.hasNbt() && stack.getNbt().getBoolean("up");
	}

	public static void toggle(ItemStack stack) {
		stack.getOrCreateNbt().putBoolean("up", !isUp(stack));
	}

	@Override
	public boolean onClicked(ItemStack thisStack, ItemStack otherStack, Slot thisSlot, ClickType clickType, PlayerEntity player, StackReference cursorStackReference) {
		if (clickType != ClickType.RIGHT) return super.onClicked(thisStack, otherStack, thisSlot, clickType, player, cursorStackReference);
		toggle(thisStack);
		return true;
	}
}
