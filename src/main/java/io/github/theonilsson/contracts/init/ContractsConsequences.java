package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.consequences.ArmRemovalConsequence;
import io.github.theonilsson.contracts.contract.consequences.ContractConsequence;
import io.github.theonilsson.contracts.contract.consequences.DeathConsequence;
import io.github.theonilsson.contracts.contract.consequences.MaxHpLossConsequence;
import io.github.theonilsson.contracts.register.Register;
import net.minecraft.util.registry.Registry;

public class ContractsConsequences implements Register<ContractConsequence> {

	public static final ContractsConsequences INSTANCE = new ContractsConsequences();

	public static final ContractConsequence ARM_REMOVAL = INSTANCE.register(Contracts.id("arm_removal"), new ArmRemovalConsequence());
	public static final ContractConsequence DEATH = INSTANCE.register(Contracts.id("death"), new DeathConsequence());
	public static final ContractConsequence MAX_HP_LOSS = INSTANCE.register(Contracts.id("max_hp_loss"), new MaxHpLossConsequence());

	private ContractsConsequences() {}

	@Override
	public Registry<ContractConsequence> registry() {
		return ContractsRegistries.CONSEQUENCE;
	}
}
