package io.github.theonilsson.contracts.contract.curse;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.ContractCurse;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class WitheringCurse implements ContractCurse {

	@Override
	public Identifier getId() {
		return Contracts.id("withering");
	}

	@Override
	public Text getName() {
		return Text.translatable("curse.contracts.withering");
	}

	@Override
	public Text getDescription() {
		return Text.translatable("curse.contracts.withering.desc");
	}

	@Override
	public void apply(ServerPlayerEntity player) {
	}

	@Override
	public void tick(ServerPlayerEntity player) {
	}
}
