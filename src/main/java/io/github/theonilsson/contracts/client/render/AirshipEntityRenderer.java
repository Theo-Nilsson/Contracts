package io.github.theonilsson.contracts.client.render;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.entity.AirshipEntity;
import io.github.theonilsson.contracts.nbt.ContractsStructureLoader;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3f;

import java.util.List;

public class AirshipEntityRenderer extends EntityRenderer<AirshipEntity> {

	private final BlockRenderManager blockRenderManager;
	private List<ContractsStructureLoader.BlockEntry> blocks;

	public AirshipEntityRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);

		Contracts.LOGGER.info("AirshipEntityRenderer initialized!");

		this.blockRenderManager = ctx.getBlockRenderManager();

		loadStructure(ctx.getResourceManager());
	}

	private void loadStructure(ResourceManager resourceManager) {

		Identifier id = Contracts.id("structures/airship.nbt");

		Contracts.LOGGER.info("Attempting to load: {}", id);
		Contracts.LOGGER.info(
			"Resource exists: {}",
			resourceManager.getResource(id).isPresent()
		);

		this.blocks = ContractsStructureLoader.load(
			resourceManager,
			id
		);

		Contracts.LOGGER.info("Loaded {} blocks!", blocks.size());
	}

	@Override
	public void render(AirshipEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
		if (blocks == null || blocks.isEmpty()) {
			Contracts.LOGGER.error("Blocks array is either null or empty!");
			super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
			return;
		}

		matrices.push();
		matrices.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(180.0F - entity.getYaw(tickDelta)));
		matrices.translate(-15.5, 0, -6.5);

		for (ContractsStructureLoader.BlockEntry block : blocks) {
			matrices.push();
			matrices.translate(block.x(), block.y(), block.z());

			blockRenderManager.renderBlockAsEntity(
				block.state(),
				matrices,
				vertexConsumers,
				light,
				OverlayTexture.DEFAULT_UV
			);

			matrices.pop();
		}

		matrices.pop();

		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	@Override
	public Identifier getTexture(AirshipEntity entity) {
		return null;
	}
}
