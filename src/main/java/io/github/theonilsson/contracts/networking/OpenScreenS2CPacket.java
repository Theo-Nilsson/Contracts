package io.github.theonilsson.contracts.networking;

import io.github.theonilsson.contracts.client.screen.ContractConfirmScreen;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.util.Hand;
import org.quiltmc.qsl.networking.api.client.ClientPlayNetworking;

public class OpenScreenS2CPacket {

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(ContractsPackets.OPEN_CONTRACT_SCREEN_ID, (client, clientPlayNetworkHandler, buf, sender) -> {
			Hand hand = buf.readEnumConstant(Hand.class);
			client.execute(() -> {
				client.setScreen(new ContractConfirmScreen(hand));
			});
		});
	}
}
