package io.github.theonilsson.contracts.contract;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public interface ContractCurse {

	Identifier getId();

	Text getName();

	Text getDescription();

	void apply(ServerPlayerEntity player);

	default void reapply(ServerPlayerEntity player) {}

	default void remove(ServerPlayerEntity player) {}

	void tick(ServerPlayerEntity player);
}
