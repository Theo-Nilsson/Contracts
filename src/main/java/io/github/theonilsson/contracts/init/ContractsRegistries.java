package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.ContractConsequence;
import io.github.theonilsson.contracts.contract.ContractCurse;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class ContractsRegistries {

	public static final Registry<ContractConsequence> CONSEQUENCES;
	public static final Registry<ContractCurse> CURSES;

	static {
		CONSEQUENCES = create(ContractConsequence.class, Contracts.id("consequences"));
		CURSES = create(ContractCurse.class, Contracts.id("curses"));
	}

	private static <T> Registry<T> create(Class<T> type, Identifier registryId) {
		return FabricRegistryBuilder.createSimple(type, registryId).buildAndRegister();
	}
}
