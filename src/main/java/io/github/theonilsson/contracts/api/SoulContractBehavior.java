package io.github.theonilsson.contracts.api;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.tag.TagKey;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@FunctionalInterface
public interface SoulContractBehavior {
	Map<Item, SoulContractBehavior> ITEM_BEHAVIORS = new HashMap<>();
	Map<TagKey<Item>, SoulContractBehavior> TAG_BEHAVIORS = new LinkedHashMap<>();

	boolean apply(ItemStack contract, Slot slot, PlayerEntity player);

	static void register(Item item, SoulContractBehavior behavior) {
		if (ITEM_BEHAVIORS.putIfAbsent(item, behavior) != null) {
			throw new IllegalStateException("Soul contract behavior already registered for " + item);
		}
	}

	static void register(TagKey<Item> tag, SoulContractBehavior behavior) {
		if (TAG_BEHAVIORS.putIfAbsent(tag, behavior) != null) {
			throw new IllegalStateException("Soul contract behavior already registered for tag " + tag.id());
		}
	}

	static boolean tryApply(ItemStack contract, Slot slot, PlayerEntity player) {
		ItemStack target = slot.getStack();

		SoulContractBehavior itemBehavior = ITEM_BEHAVIORS.get(target.getItem());
		if (itemBehavior != null && itemBehavior.apply(contract, slot, player)) return true;

		for (var entry : TAG_BEHAVIORS.entrySet()) {
			if (target.isIn(entry.getKey()) && entry.getValue().apply(contract, slot, player)) {
				return true;
			}
		}

		return false;
	}
}
