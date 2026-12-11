package io.github.theonilsson.contracts.networking;

import io.github.theonilsson.contracts.contract.ContractManager;
import io.github.theonilsson.contracts.component.item.ContractComponent;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.quiltmc.qsl.networking.api.ServerPlayNetworking;

public class SignContractC2SPacket {

	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(ContractsPackets.SIGN_CONTRACT_ID, (server, player, handler, buf, sender) -> {
			Hand hand = buf.readEnumConstant(Hand.class);

			server.execute(() -> {
				ItemStack stack = player.getStackInHand(hand);
				if (stack.isOf(ContractsItems.CONTRACT)) {
					ContractComponent comp = ContractComponent.KEY.get(stack);
					comp.setSignerUUID(player.getUuid());
					ContractManager.signContract(player.getWorld(), comp.getHolderUUID(), player.getUuid());
					ContractComponent.KEY.sync(stack);
				}
			});
		});
	}
}
