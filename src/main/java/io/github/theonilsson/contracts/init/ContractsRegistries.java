package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.consequences.ContractConsequence;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

public class ContractsRegistries {

	public static final Registry<ContractConsequence> CONSEQUENCE;

	static {
		CONSEQUENCE = create(ContractConsequence.class, Contracts.id("consequences"));
	}

	private static <T> Registry<T> create(Class<T> type, Identifier registryId) {
		return FabricRegistryBuilder.createSimple(type, registryId).buildAndRegister();
	}

	public static void init() {
		Contracts.LOGGER.info("Registering registries for {}", Contracts.MOD_ID);
	}
}
