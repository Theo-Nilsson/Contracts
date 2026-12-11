package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.ContractConsequence;
import io.github.theonilsson.contracts.contract.consequence.ArmRemoval;
import io.github.theonilsson.contracts.contract.consequence.Death;
import io.github.theonilsson.contracts.contract.consequence.MaxHealthLoss;
import io.github.theonilsson.contracts.contract.consequence.RandomCurse;
import io.github.theonilsson.contracts.registry.Register;
import net.minecraft.util.registry.Registry;

public class ContractsConsequences implements Register<ContractConsequence> {

	public static final ContractsConsequences INSTANCE = new ContractsConsequences();

	public static final ContractConsequence DEATH = INSTANCE.register("death", new Death());
	public static final ContractConsequence MAX_HEALTH_LOSS = INSTANCE.register("max_health_loss", new MaxHealthLoss());
	public static final ContractConsequence RANDOM_CURSE = INSTANCE.register("random_curse", new RandomCurse());
	public static final ContractConsequence ARM_REMOVAL = INSTANCE.register("arm_removal", new ArmRemoval());

	private ContractsConsequences() {}

	@Override
	public Registry<ContractConsequence> registry() {
		return ContractsRegistries.CONSEQUENCES;
	}

	public void init() {
		Contracts.LOGGER.info("Registering consequences for {}", Contracts.MOD_ID);
	}
}
