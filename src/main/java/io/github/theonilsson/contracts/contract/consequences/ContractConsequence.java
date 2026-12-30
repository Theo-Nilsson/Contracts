package io.github.theonilsson.contracts.contract.consequences;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public interface ContractConsequence {

	void apply(ServerPlayerEntity player);
	Text getDescription();
	Identifier getIcon();
}
