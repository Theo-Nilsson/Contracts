package io.github.theonilsson.contracts.networking;

import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.item.ItemStack;
import org.quiltmc.qsl.networking.api.client.ClientPlayNetworking;

public class ShowContractFlashS2CPacket {

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(ContractsPackets.SHOW_CONTRACT_FLASH_ID, (client, clientPlayNetworkHandler, buf, sender) -> {
			ItemStack stack = buf.readItemStack();
			client.execute(() -> {
				client.gameRenderer.showFloatingItem(stack);
			});
		});
	}
}
