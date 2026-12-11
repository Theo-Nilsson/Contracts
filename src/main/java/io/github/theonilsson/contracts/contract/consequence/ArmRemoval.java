package io.github.theonilsson.contracts.contract.consequence;

import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import io.github.theonilsson.contracts.contract.ContractConsequence;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;

public class ArmRemoval implements ContractConsequence {

	@Override
	public void apply(ServerPlayerEntity signer) {
		ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(signer);
		if (comp.getRemovedArms().contains(Arm.LEFT)) comp.addRemovedArm(Arm.RIGHT);
		else comp.addRemovedArm(Arm.LEFT);
		ContractsPlayerComponent.KEY.sync(signer);
	}

	@Override
	public Text getDescription() {
		return Text.translatable("consequence.contracts.arm_removal");
	}

	@Override
	public Identifier getTexture() {
		return new Identifier("textures/item/iron_sword.png");
	}
}
