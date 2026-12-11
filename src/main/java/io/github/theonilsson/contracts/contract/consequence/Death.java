package io.github.theonilsson.contracts.contract.consequence;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.ContractConsequence;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class Death implements ContractConsequence {

	@Override
	public void apply(ServerPlayerEntity signer) {
		signer.kill();
	}

	@Override
	public Text getDescription() {
		return Text.translatable("consequence.contracts.death");
	}

	@Override
	public Identifier getTexture() {
		return Contracts.id("textures/consequence/skull.png");
	}
}
