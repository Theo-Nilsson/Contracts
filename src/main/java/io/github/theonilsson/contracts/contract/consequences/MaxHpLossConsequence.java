package io.github.theonilsson.contracts.contract.consequences;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.component.entity.DebuffComponent;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class MaxHpLossConsequence implements ContractConsequence {

	@Override
	public void apply(ServerPlayerEntity player) {
		DebuffComponent debuff = DebuffComponent.KEY.get(player);
		debuff.addMaxHpLost(4);
		DebuffComponent.KEY.sync(player);
	}

	@Override
	public Text getDescription() {
		return Text.translatable("consequence.contracts.max_health_loss");
	}

	@Override
	public Identifier getIcon() {
		return Contracts.id("textures/consequence/broken_heart.png");
	}
}
