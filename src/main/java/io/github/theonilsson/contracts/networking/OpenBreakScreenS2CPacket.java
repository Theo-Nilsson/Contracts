package io.github.theonilsson.contracts.networking;

import io.github.theonilsson.contracts.client.screen.ContractBreakingScreen;
import io.github.theonilsson.contracts.client.screen.ContractConfirmScreen;
import io.github.theonilsson.contracts.contract.ContractConsequence;
import io.github.theonilsson.contracts.init.ContractsConsequences;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.util.Hand;
import org.quiltmc.qsl.networking.api.client.ClientPlayNetworking;

import java.util.List;

public class OpenBreakScreenS2CPacket {

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(ContractsPackets.OPEN_CONTRACT_BREAK_SCREEN_ID, (client, clientPlayNetworkHandler, buf, sender) -> {
			List<ContractConsequence> consequences = ContractsConsequences.INSTANCE.registry().stream().toList();
			Hand hand = buf.readEnumConstant(Hand.class);
			client.execute(() -> {
				client.setScreen(new ContractBreakingScreen(consequences, hand));
			});
		});
	}
}
