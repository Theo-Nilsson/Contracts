package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.world.GameRules;

public class ContractsGameRules {

	public static final GameRules.Key<GameRules.BooleanRule> ALLOW_SELF_SIGNING =
		GameRuleRegistry.register("allowSelfSigning", GameRules.Category.MISC, GameRuleFactory.createBooleanRule(false));
	public static final GameRules.Key<GameRules.BooleanRule> INFINITE_CONTRACT_TELEPORTING =
		GameRuleRegistry.register("infiniteContractTeleporting", GameRules.Category.MISC, GameRuleFactory.createBooleanRule(true));
	public static final GameRules.Key<GameRules.BooleanRule> DISABLE_CAPTIVITY =
		GameRuleRegistry.register("disableCaptivity", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(false));

	public static void init() {
		Contracts.LOGGER.info("Registering game rules for {}", Contracts.MOD_ID);
	}
}
