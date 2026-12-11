package io.github.theonilsson.contracts.parry;

import io.github.theonilsson.contracts.init.ContractsItems;
import net.minecraft.server.network.ServerPlayerEntity;

public class ParryState {
	public int parryTicks = 0;
	public int cooldownTicks = 0;

	public boolean isParrying() {
		return parryTicks > 0;
	}

	public boolean canParry() {
		return parryTicks == 0 && cooldownTicks == 0;
	}

	public void startParry() {
		if (!canParry()) return;

		parryTicks = 10; // 0.5 seconds
	}

	public void successfulParry(ServerPlayerEntity player) {
		parryTicks = 0;
		cooldownTicks = 50; // 2.5 seconds

		player.getItemCooldownManager().set(
			ContractsItems.ELSEWHERE_SWORD, 50
		);
	}

	public void failedParry(ServerPlayerEntity player) {
		parryTicks = 0;
		cooldownTicks = 100; // 5 seconds

		player.getItemCooldownManager().set(
			ContractsItems.ELSEWHERE_SWORD, 100
		);
	}

	public void tick(ServerPlayerEntity player) {
		if (cooldownTicks > 0) {
			cooldownTicks--;
		}

		if (parryTicks > 0) {
			parryTicks--;

			if (parryTicks == 0) {
				failedParry(player);
			}
		}
	}
}
