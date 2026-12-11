package io.github.theonilsson.contracts.networking;

import io.github.theonilsson.contracts.component.entity.BoundStackComponent;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.item.ItemStack;
import org.quiltmc.qsl.networking.api.ServerPlayNetworking;

import java.util.UUID;

public class CreativeBindC2SPacket {

	public static void register() {
		ServerPlayNetworking.registerGlobalReceiver(ContractsPackets.CREATIVE_BIND_ID, (server, player, handler, buf, responseSender) -> {
			UUID id = buf.readUuid();
			ItemStack stack = buf.readItemStack();

			server.execute(() -> {
				BoundStackComponent.KEY.get(player).set(stack, id);
				BoundStackComponent.KEY.sync(player);
			});
		});
	}
}
