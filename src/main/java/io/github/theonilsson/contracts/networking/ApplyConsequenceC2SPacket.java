package io.github.theonilsson.contracts.networking;

import io.github.theonilsson.contracts.component.item.ContractComponent;
import io.github.theonilsson.contracts.contract.ContractConsequence;
import io.github.theonilsson.contracts.init.ContractsConsequences;
import io.github.theonilsson.contracts.init.ContractsPackets;
import io.github.theonilsson.contracts.item.ContractItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.quiltmc.qsl.networking.api.PacketByteBufs;
import org.quiltmc.qsl.networking.api.ServerPlayNetworking;

import java.util.UUID;

public class ApplyConsequenceC2SPacket {

	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(ContractsPackets.APPLY_CONSEQUENCE_ID, (server, player, handler, buf, sender) -> {
			Identifier id = buf.readIdentifier();
			Hand hand = buf.readEnumConstant(Hand.class);

			server.execute(() -> {
				ContractConsequence consequence = ContractsConsequences.INSTANCE.get(id);
				if (consequence == null) return;
				ItemStack stack = player.getStackInHand(hand);
				UUID uuid = ContractComponent.KEY.get(stack).getSignerUUID();
				if (uuid == null) return;
				ServerPlayerEntity signer = server.getPlayerManager().getPlayer(uuid);
				if (signer == null) return;
				consequence.apply(signer);
				PacketByteBuf buf1 = PacketByteBufs.create();
				buf1.writeItemStack(stack);
				ServerPlayNetworking.send(signer, ContractsPackets.SHOW_CONTRACT_FLASH_ID, buf);
			});
		});
	}
}
