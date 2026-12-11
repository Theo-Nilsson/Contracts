package io.github.theonilsson.contracts.client.render;

import io.github.theonilsson.contracts.entity.BrutusDaggerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3f;

public class BrutusDaggerRenderer extends EntityRenderer<BrutusDaggerEntity> {

	private static final float SPIN_SPEED = 40.0F;
	private static final float SCALE = 0.75F;

	private final ItemRenderer itemRenderer;

	public BrutusDaggerRenderer(EntityRendererFactory.Context ctx) {
		super(ctx);
		this.itemRenderer = ctx.getItemRenderer();
	}

	@Override
	public void render(BrutusDaggerEntity entity, float yaw, float tickDelta, MatrixStack matrices,
					   VertexConsumerProvider vertexConsumers, int light) {
		matrices.push();

		matrices.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(MathHelper.lerp(tickDelta, entity.prevYaw, entity.getYaw()) - 90.0F));
		matrices.multiply(Vec3f.POSITIVE_Z.getDegreesQuaternion(MathHelper.lerp(tickDelta, entity.prevPitch, entity.getPitch())));

		if (!entity.isInGround()) {
			matrices.multiply(Vec3f.POSITIVE_Z.getDegreesQuaternion(-(entity.age + tickDelta) * SPIN_SPEED));
		}

		matrices.multiply(Vec3f.POSITIVE_Z.getDegreesQuaternion(-45.0F));

		matrices.scale(SCALE, SCALE, SCALE);

		itemRenderer.renderItem(entity.getStack(), ModelTransformation.Mode.NONE, light,
			OverlayTexture.DEFAULT_UV, matrices, vertexConsumers, entity.getId());

		matrices.pop();
		super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
	}

	@Override
	public Identifier getTexture(BrutusDaggerEntity entity) {
		return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
	}
}
