package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.ContractCurse;
import io.github.theonilsson.contracts.contract.curse.ForsakenCurse;
import io.github.theonilsson.contracts.contract.curse.SalmonellaCurse;
import io.github.theonilsson.contracts.contract.curse.UnrestCurse;
import io.github.theonilsson.contracts.contract.curse.WitheringCurse;
import io.github.theonilsson.contracts.registry.Register;
import net.minecraft.util.registry.Registry;

public class ContractsCurses implements Register<ContractCurse> {

	public static final ContractsCurses INSTANCE = new ContractsCurses();

	public static final ContractCurse FORSAKEN = INSTANCE.register(new ForsakenCurse());
	public static final ContractCurse UNREST = INSTANCE.register(new UnrestCurse());
	public static final ContractCurse SALMONELLA = INSTANCE.register(new SalmonellaCurse());
	public static final ContractCurse WITHERING = INSTANCE.register(new WitheringCurse());

	private ContractsCurses() {}

	public ContractCurse register(ContractCurse curse) {
		return register(curse.getId(), curse);
	}

	@Override
	public Registry<ContractCurse> registry() {
		return ContractsRegistries.CURSES;
	}

	public void init() {
		Contracts.LOGGER.info("Registering curses for {}", Contracts.MOD_ID);
	}
}
