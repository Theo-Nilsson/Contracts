package io.github.theonilsson.contracts.compat.condition.entity;

import io.github.apace100.apoli.data.ApoliDataTypes;
import io.github.apace100.apoli.power.factory.condition.ConditionFactory;
import io.github.apace100.apoli.util.Comparison;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.component.world.ContractWorldComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public class ContractHolderCondition {

	public static boolean condition(SerializableData.Instance data, Entity entity) {
		Comparison comparison = data.get("comparison");
		int compareTo = data.getInt("compare_to");
		ContractWorldComponent comp = ContractWorldComponent.KEY.get(entity.world);
		if (!(entity instanceof PlayerEntity player)) return false;
		int signedContracts = comp.getSignedContracts(player.getUuid());
		return comparison.compare(signedContracts, compareTo);
	}

	public static ConditionFactory<Entity> getFactory() {
		return new ConditionFactory<>(
			Contracts.id("contracts_held"),
			new SerializableData()
				.add("comparison", ApoliDataTypes.COMPARISON)
				.add("compare_to", SerializableDataTypes.INT),
			ContractHolderCondition::condition
		);
	}
}
