package io.github.theonilsson.contracts.contract.consequences;

import io.github.theonilsson.contracts.component.entity.DebuffComponent;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;

public class ArmRemovalConsequence implements ContractConsequence {

	@Override
	public void apply(ServerPlayerEntity player) {
		DebuffComponent debuff = DebuffComponent.KEY.get(player);
		if (debuff.isArmRemoved(Arm.LEFT)) debuff.setArmRemoved(Arm.RIGHT);
		else debuff.setArmRemoved(Arm.LEFT);
		DebuffComponent.KEY.sync(player);
	}

	@Override
	public Text getDescription() {
		return Text.translatable("consequence.contracts.arm_removal");
	}

	@Override
	public Identifier getIcon() {
		return new Identifier("textures/item/iron_sword.png");
	}
}
