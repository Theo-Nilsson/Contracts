package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import net.minecraft.item.Item;
import net.minecraft.tag.TagKey;
import net.minecraft.util.registry.Registry;

public class ContractsTags {

	public static class ItemTags {

		public static final TagKey<Item> NO_SOULBOUND = register("no_soulbound");

		private static TagKey<Item> register(String tagId) {
			return TagKey.of(Registry.ITEM_KEY, Contracts.id(tagId));
		}
	}
}
