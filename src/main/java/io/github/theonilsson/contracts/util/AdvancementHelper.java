package io.github.theonilsson.contracts.util;

import io.github.theonilsson.contracts.Contracts;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class AdvancementHelper {
	public static void grantAdvancement(MinecraftServer server, Identifier id, ServerPlayerEntity player) {
		Advancement advancement = server.getAdvancementLoader().get(id);
		AdvancementProgress progress = player.getAdvancementTracker().getProgress(advancement);
		if (!progress.isDone()) {
			for (String criterion : progress.getUnobtainedCriteria()) {
				Contracts.LOGGER.debug("{}: {}", criterion, progress.isDone());
				player.getAdvancementTracker().grantCriterion(advancement, criterion);
			}
		}
	}

	public static boolean hasParentAchievement(MinecraftServer server, Identifier id, ServerPlayerEntity player) {
		Advancement advancement = server.getAdvancementLoader().get(id);
		if (advancement == null) return false;
		Advancement old = advancement.getParent();
		AdvancementProgress progress = player.getAdvancementTracker().getProgress(old);
		return progress.isDone();
	}
}
