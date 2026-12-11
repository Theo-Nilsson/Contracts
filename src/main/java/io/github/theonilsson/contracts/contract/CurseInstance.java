package io.github.theonilsson.contracts.contract;

public class CurseInstance {

	private final ContractCurse curse;

	public CurseInstance(ContractCurse curse) {
		this.curse = curse;
	}

	public ContractCurse getCurse() {
		return curse;
	}
}
