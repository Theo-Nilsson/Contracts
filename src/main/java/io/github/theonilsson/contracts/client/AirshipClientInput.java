package io.github.theonilsson.contracts.client;

import io.github.theonilsson.contracts.entity.AirshipEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import org.quiltmc.loader.api.minecraft.ClientOnly;

@ClientOnly
public final class AirshipClientInput {
	public static void read(AirshipEntity ship) {
		MinecraftClient mc = MinecraftClient.getInstance();
		GameOptions options = mc.options;
		ship.setInputs(
			options.leftKey.isPressed(),
			options.rightKey.isPressed(),
			options.forwardKey.isPressed(),
			options.backKey.isPressed(),
			options.jumpKey.isPressed(),
			options.sprintKey.isPressed()
		);
	}
}
