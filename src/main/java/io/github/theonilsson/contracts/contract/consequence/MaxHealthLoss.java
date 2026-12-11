package io.github.theonilsson.contracts.contract.consequence;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import io.github.theonilsson.contracts.contract.ContractConsequence;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class MaxHealthLoss implements ContractConsequence {

	@Override
	public void apply(ServerPlayerEntity signer) {
		ContractsPlayerComponent component = ContractsPlayerComponent.KEY.get(signer);
		component.setMaxHealthLoss(component.getMaxHealthLoss() + 4);
	}

	@Override
	public Text getDescription() {
		return Text.translatable("consequence.contracts.max_health_loss");
	}

	@Override
	public Identifier getTexture() {
		return Contracts.id("textures/consequence/broken_heart.png");
	}
}
