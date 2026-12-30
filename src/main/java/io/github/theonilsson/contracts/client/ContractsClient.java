package io.github.theonilsson.contracts.client;

import io.github.theonilsson.contracts.init.ContractsBlocks;
import io.github.theonilsson.contracts.network.OpenBreakScreenS2CPacket;
import io.github.theonilsson.contracts.network.OpenScreenS2CPacket;
import io.github.theonilsson.contracts.network.ShowContractFlashS2CPacket;
import net.minecraft.client.render.RenderLayer;
import org.quiltmc.loader.api.ModContainer;
import org.quiltmc.qsl.base.api.entrypoint.client.ClientModInitializer;
import org.quiltmc.qsl.block.extensions.api.client.BlockRenderLayerMap;

public class ContractsClient implements ClientModInitializer {

	@Override
	public void onInitializeClient(ModContainer mod) {
		OpenBreakScreenS2CPacket.register();
		OpenScreenS2CPacket.register();
		ShowContractFlashS2CPacket.register();

		BlockRenderLayerMap.put(RenderLayer.getCutout(), ContractsBlocks.AETHER_CLUSTER);
		BlockRenderLayerMap.put(RenderLayer.getCutout(), ContractsBlocks.LARGE_AETHER_BUD);
		BlockRenderLayerMap.put(RenderLayer.getCutout(), ContractsBlocks.MEDIUM_AETHER_BUD);
		BlockRenderLayerMap.put(RenderLayer.getCutout(), ContractsBlocks.SMALL_AETHER_BUD);
	}
}
