package io.github.theonilsson.contracts.client;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.client.render.AirshipEntityRenderer;
import io.github.theonilsson.contracts.client.render.BrutusDaggerRenderer;
import io.github.theonilsson.contracts.client.render.CloakRenderer;
import io.github.theonilsson.contracts.client.render.SyringeProjectileRenderer;
import io.github.theonilsson.contracts.init.ContractsBlocks;
import io.github.theonilsson.contracts.init.ContractsEntities;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.item.BrutusDaggerItem;
import io.github.theonilsson.contracts.item.SyringeItem;
import io.github.theonilsson.contracts.networking.OpenBreakScreenS2CPacket;
import io.github.theonilsson.contracts.networking.OpenScreenS2CPacket;
import io.github.theonilsson.contracts.networking.ShowContractFlashS2CPacket;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.impl.client.rendering.ArmorRendererRegistryImpl;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.entity.EmptyEntityRenderer;
import net.minecraft.item.DyeableItem;
import org.quiltmc.loader.api.ModContainer;
import org.quiltmc.qsl.base.api.entrypoint.client.ClientModInitializer;
import org.quiltmc.qsl.block.extensions.api.client.BlockRenderLayerMap;

public class ContractsClient implements ClientModInitializer {

	@Override
	public void onInitializeClient(ModContainer mod) {
		OpenScreenS2CPacket.register();
		OpenBreakScreenS2CPacket.register();
		ShowContractFlashS2CPacket.register();

		EntityRendererRegistry.register(ContractsEntities.SYRINGE_PROJECTILE, SyringeProjectileRenderer::new);
		EntityRendererRegistry.register(ContractsEntities.AIRSHIP, AirshipEntityRenderer::new);
		EntityRendererRegistry.register(ContractsEntities.AIRSHIP_PART, EmptyEntityRenderer::new);
		EntityRendererRegistry.register(ContractsEntities.BRUTUS_DAGGER, BrutusDaggerRenderer::new);
		ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
			if (tintIndex != 0) {
				return -1;
			}

			var effect = SyringeItem.getEffect(stack);
			return effect == null ? -1 : effect.getEffectType().getColor();
		}, ContractsItems.SYRINGE);

		BlockRenderLayerMap.put(RenderLayer.getCutout(), ContractsBlocks.AETHER_CORE);
		BlockRenderLayerMap.put(RenderLayer.getCutout(), ContractsBlocks.HEAVY_CORE);

		BlockRenderLayerMap.put(RenderLayer.getCutout(), ContractsBlocks.AETHER_CLUSTER);
		BlockRenderLayerMap.put(RenderLayer.getCutout(), ContractsBlocks.LARGE_AETHER_BUD);
		BlockRenderLayerMap.put(RenderLayer.getCutout(), ContractsBlocks.MEDIUM_AETHER_BUD);
		BlockRenderLayerMap.put(RenderLayer.getCutout(), ContractsBlocks.SMALL_AETHER_BUD);

		ModelPredicateProviderRegistry.register(
			ContractsItems.BRUTUS,
			Contracts.id("melee_mode"),
			(stack, world, entity, seed) -> BrutusDaggerItem.isMeleeMode(stack) ? 1.0F : 0.0F
		);

		EntityModelLayerRegistry.registerModelLayer(CloakRenderer.WIDE_LAYER, () -> CloakRenderer.getTexturedModelData(new Dilation(0.3f), false));
		EntityModelLayerRegistry.registerModelLayer(CloakRenderer.SLIM_LAYER, () -> CloakRenderer.getTexturedModelData(new Dilation(0.3f), true));

		ArmorRendererRegistryImpl.register(new CloakRenderer(), ContractsItems.CLOAK);

		ColorProviderRegistry.ITEM.register(
			(stack, tintIndex) -> tintIndex == 0 ? ((DyeableItem) stack.getItem()).getColor(stack) : -1,
			ContractsItems.CLOAK);
	}
}
