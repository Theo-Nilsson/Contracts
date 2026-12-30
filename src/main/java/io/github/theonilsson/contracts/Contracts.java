package io.github.theonilsson.contracts;

import io.github.theonilsson.contracts.event.ContractsEvents;
import io.github.theonilsson.contracts.init.*;
import io.github.theonilsson.contracts.network.ApplyConsequenceC2SPacket;
import io.github.theonilsson.contracts.network.ShrinkItemStackC2SPacket;
import io.github.theonilsson.contracts.network.SignContractC2SPacket;
import net.minecraft.util.Identifier;
import org.quiltmc.loader.api.ModContainer;
import org.quiltmc.qsl.base.api.entrypoint.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Contracts implements ModInitializer {

	public static final String MOD_ID = "contracts";
	public static final Logger LOGGER = LoggerFactory.getLogger("Contracts");

	@Override
	public void onInitialize(ModContainer mod) {
		LOGGER.info("Hello Quilt world from {}!", mod.metadata().name());

		ContractsRegistries.init();
		ContractsItems.INSTANCE.init();
		ContractsBlocks.INSTANCE.init();
		ContractsEffects.INSTANCE.init();
		ContractsConsequences.INSTANCE.init();
		ContractsEvents.init();
		ContractsGameRules.init();

		ApplyConsequenceC2SPacket.register();
		ShrinkItemStackC2SPacket.register();
		SignContractC2SPacket.register();
	}

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}
}
