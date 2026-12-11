package io.github.theonilsson.contracts.networking;

import io.github.theonilsson.contracts.contract.ContractConsequence;
import io.github.theonilsson.contracts.contract.ContractManager;
import io.github.theonilsson.contracts.init.ContractsConsequences;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.util.Identifier;
import org.quiltmc.qsl.networking.api.ServerPlayNetworking;

import java.util.UUID;

public class BreakContractC2SPacket {

	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(ContractsPackets.BREAK_CONTRACT_ID, (server, player, handler, buf, sender) -> {
			UUID holder = buf.readUuid();
			UUID signer = buf.readUuid();

			server.execute(() -> {
				ContractManager.breakContract(player.getWorld(), holder, signer);
			});
		});
	}
}
