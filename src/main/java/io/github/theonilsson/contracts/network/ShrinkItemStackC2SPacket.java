package io.github.theonilsson.contracts.network;

import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.util.Hand;
import org.quiltmc.qsl.networking.api.ServerPlayNetworking;

public class ShrinkItemStackC2SPacket {

	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(ContractsPackets.SHRINK_ITEM_STACK, (server, player, handler, buf, sender) -> {
			Hand hand = buf.readEnumConstant(Hand.class);

			server.execute(() -> {
				player.getStackInHand(hand).decrement(1);
			});
		});
	}
}
