package io.github.theonilsson.contracts.contract;

import io.github.theonilsson.contracts.component.world.ContractWorldComponent;
import net.minecraft.server.world.ServerWorld;

import java.util.UUID;

public class ContractManager {

	public static void signContract(ServerWorld world, UUID holder, UUID signer) {
		if (holder.equals(signer)) return;

		ContractWorldComponent.KEY
			.get(world)
			.addSignedContract(holder);
		ContractWorldComponent.KEY.sync(world);
	}

	public static void breakContract(ServerWorld world, UUID holder, UUID signer) {
		if (holder.equals(signer)) return;

		ContractWorldComponent.KEY
			.get(world)
			.removeSignedContract(signer);
		ContractWorldComponent.KEY.sync(world);
	}

	public static int getSignedContracts(ServerWorld world, UUID player) {
		return ContractWorldComponent.KEY
			.get(world)
			.getSignedContracts(player);
	}
}
