package io.github.theonilsson.contracts.contract.consequences;

import io.github.theonilsson.contracts.Contracts;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class DeathConsequence implements ContractConsequence {

	@Override
	public void apply(ServerPlayerEntity player) {
		player.kill();
	}

	@Override
	public Text getDescription() {
		return Text.translatable("consequence.contracts.death");
	}

	@Override
	public Identifier getIcon() {
		return Contracts.id("textures/consequence/death.png");
	}
}
