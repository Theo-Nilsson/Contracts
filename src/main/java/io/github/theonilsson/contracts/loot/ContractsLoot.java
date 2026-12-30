package io.github.theonilsson.contracts.loot;

import io.github.theonilsson.contracts.init.ContractsItems;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;

public class ContractsLoot {

	public static void register() {
		LootTableEvents.MODIFY.register((resourceManager, lootManager, id, table, source) -> {
			if (!source.isBuiltin()) return;

			if (id.getNamespace().equals("minecraft") && id.getPath().startsWith("chests/village/")) {
				table.pool(LootPool.builder()
					.rolls(ConstantLootNumberProvider.create(1))
					.conditionally(RandomChanceLootCondition.builder(0.25f))
					.with(ItemEntry.builder(ContractsItems.STAMP))
					.build());
			}
		});
	}
}
