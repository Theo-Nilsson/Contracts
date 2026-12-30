package io.github.theonilsson.contracts.network;

import io.github.theonilsson.contracts.component.item.ContractComponent;
import io.github.theonilsson.contracts.contract.consequences.ContractConsequence;
import io.github.theonilsson.contracts.init.ContractsConsequences;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.quiltmc.qsl.networking.api.ServerPlayNetworking;

import java.util.UUID;

public class ApplyConsequenceC2SPacket {

	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(ContractsPackets.APPLY_CONSEQUENCE, (server, player, handler, buf, sender) -> {
			Identifier id = buf.readIdentifier();
			Hand hand = buf.readEnumConstant(Hand.class);

			server.execute(() -> {
				ItemStack stack = player.getStackInHand(hand);
				if (stack.isOf(ContractsItems.CONTRACT)) {
					ContractComponent comp = ContractComponent.KEY.get(stack);
					UUID signerUUID = comp.getSignerUUID();
					ServerPlayerEntity playerEntity = server.getPlayerManager().getPlayer(signerUUID);

					ContractConsequence consequence = ContractsConsequences.INSTANCE.registry().get(id);
					if (consequence == null) return;

					consequence.apply(playerEntity);
				}
			});
		});
	}
}
