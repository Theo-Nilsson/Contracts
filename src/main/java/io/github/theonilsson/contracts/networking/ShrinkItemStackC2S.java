package io.github.theonilsson.contracts.networking;

import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.quiltmc.qsl.networking.api.ServerPlayNetworking;

public class ShrinkItemStackC2S {

	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(ContractsPackets.SHRINK_ITEM_STACK_ID, (server, player, handler, buf, sender) -> {
			Hand hand = buf.readEnumConstant(Hand.class);

			server.execute(() -> {
				ItemStack stack = player.getStackInHand(hand);
				stack.decrement(1);
			});
		});
	}
}
