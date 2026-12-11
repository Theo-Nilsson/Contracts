package io.github.theonilsson.contracts.parry;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ParryManager {

	private static final Map<UUID, ParryState> STATES = new HashMap<>();

	private ParryManager() {
	}

	/**
	 * Gets or creates the parry state for a player.
	 */
	public static ParryState get(ServerPlayerEntity player) {
		return STATES.computeIfAbsent(
			player.getUuid(),
			uuid -> new ParryState()
		);
	}

	/**
	 * Removes a player's parry state.
	 */
	public static void remove(ServerPlayerEntity player) {
		STATES.remove(player.getUuid());
	}

	/**
	 * Ticks a players state.
	 */
	public static void tick(ServerPlayerEntity player) {
		STATES.computeIfAbsent(
			player.getUuid(),
			uuid -> new ParryState()
		).tick(player);
	}

	/**
	 * Ticks all player's states
	 */
	public static void tickAll(MinecraftServer server) {
		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
			tick(player);
		}
	}

	/**
	 * Clears all states.
	 */
	public static void clear() {
		STATES.clear();
	}
}
