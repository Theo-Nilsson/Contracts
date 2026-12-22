package io.github.theonilsson.contracts;

import io.github.theonilsson.contracts.event.ContractsEvents;
import io.github.theonilsson.contracts.init.*;
import io.github.theonilsson.contracts.init.compat.ContractsEntityConditions;
import io.github.theonilsson.contracts.networking.ApplyConsequenceC2SPacket;
import io.github.theonilsson.contracts.networking.CreativeBindC2SPacket;
import io.github.theonilsson.contracts.networking.ShrinkItemStackC2S;
import io.github.theonilsson.contracts.networking.SignContractC2SPacket;
import io.github.theonilsson.contracts.recipe.FoodContractRecipe;
import io.github.theonilsson.contracts.recipe.ShapedScientistRecipe;
import io.github.theonilsson.contracts.recipe.SyringeCraftingRecipe;
import io.github.theonilsson.contracts.recipe.SyringeMixingRecipe;
import net.minecraft.block.cauldron.CauldronBehavior;
import net.minecraft.util.Identifier;
import org.quiltmc.loader.api.ModContainer;
import org.quiltmc.loader.api.QuiltLoader;
import org.quiltmc.qsl.base.api.entrypoint.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Contracts implements ModInitializer {

	public static final String MOD_ID = "contracts";
	public static final Logger LOGGER = LoggerFactory.getLogger("Contracts");

	@Override
	public void onInitialize(ModContainer mod) {
		LOGGER.info("Hello Quilt world from {}!", mod.metadata().name());

		ContractsItems.INSTANCE.init();
		ContractsBlocks.INSTANCE.init();
		ContractsEffects.INSTANCE.init();
		ContractsEntities.INSTANCE.init();
		ContractsEnchantments.INSTANCE.init();
		ShapedScientistRecipe.init();
		SyringeMixingRecipe.init();
		SyringeCraftingRecipe.init();
		FoodContractRecipe.init();
		ContractsCurses.INSTANCE.init();
		ContractsConsequences.INSTANCE.init();
		ContractsGameRules.init();

		ContractsEvents.init();

		if (QuiltLoader.isModLoaded("origins")) {
			ContractsEntityConditions.INSTANCE.init();
		}

		ApplyConsequenceC2SPacket.register();
		CreativeBindC2SPacket.register();
		ShrinkItemStackC2S.register();
		SignContractC2SPacket.register();

		CauldronBehavior.WATER_CAULDRON_BEHAVIOR.put(ContractsItems.CLOAK, CauldronBehavior.CLEAN_DYEABLE_ITEM);
	}

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}
}
