package io.github.theonilsson.contracts.contract;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public interface ContractConsequence {

	void apply(ServerPlayerEntity signer);

	Text getDescription();
	Identifier getTexture();
}
