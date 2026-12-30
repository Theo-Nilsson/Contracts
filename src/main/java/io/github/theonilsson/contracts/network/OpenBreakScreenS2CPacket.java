package io.github.theonilsson.contracts.network;

import io.github.theonilsson.contracts.client.screen.ContractBreakingScreen;
import io.github.theonilsson.contracts.client.screen.ContractConfirmScreen;
import io.github.theonilsson.contracts.init.ContractsConsequences;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.util.Hand;
import org.quiltmc.qsl.networking.api.client.ClientPlayNetworking;

public class OpenBreakScreenS2CPacket {

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(ContractsPackets.OPEN_BREAK_SCREEN, (client, clientPlayNetworkHandler, buf, sender) -> {
			Hand hand = buf.readEnumConstant(Hand.class);
			client.execute(() -> {
				client.setScreen(new ContractBreakingScreen(ContractsConsequences.INSTANCE.registry().stream().toList(), hand));
			});
		});
	}
}
