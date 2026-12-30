package io.github.theonilsson.contracts.network;

import io.github.theonilsson.contracts.client.screen.ContractConfirmScreen;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.quiltmc.qsl.networking.api.client.ClientPlayNetworking;

public class ShowContractFlashS2CPacket {

	public static void register() {
		ClientPlayNetworking.registerGlobalReceiver(ContractsPackets.SHOW_ITEM_FLASH, (client, clientPlayNetworkHandler, buf, sender) -> {
			ItemStack itemStack = buf.readItemStack();
			client.execute(() -> {
				client.gameRenderer.showFloatingItem(itemStack);
			});
		});
	}
}
