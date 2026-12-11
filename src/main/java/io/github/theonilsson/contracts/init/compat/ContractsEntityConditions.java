package io.github.theonilsson.contracts.init.compat;

import io.github.apace100.apoli.power.factory.condition.ConditionFactory;
import io.github.apace100.apoli.registry.ApoliRegistries;
import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.compat.condition.entity.ContractHolderCondition;
import io.github.theonilsson.contracts.registry.ConditionalRegister;
import net.minecraft.entity.Entity;
import net.minecraft.util.registry.Registry;
import org.jetbrains.annotations.Nullable;
import org.quiltmc.loader.api.QuiltLoader;

public class ContractsEntityConditions implements ConditionalRegister<ConditionFactory<Entity>> {

	public static final ContractsEntityConditions INSTANCE = new ContractsEntityConditions();

	public static final ConditionFactory<Entity> CONTRACT_HOLDER = INSTANCE.register(ContractHolderCondition.getFactory());

	private ContractsEntityConditions() {}

	@Override
	public boolean shouldRegister() {
		return QuiltLoader.isModLoaded("origins");
	}

	@Override
	public Registry<ConditionFactory<Entity>> registry() {
		return ApoliRegistries.ENTITY_CONDITION;
	}

	public @Nullable ConditionFactory<Entity> register(ConditionFactory<Entity> entityConditionFactory) {
		return ConditionalRegister.super.register(entityConditionFactory.getSerializerId(), entityConditionFactory);
	}

	public void init() {
		Contracts.LOGGER.info("Registering entity conditions for {}", Contracts.MOD_ID);
	}
}
