package io.github.theonilsson.contracts.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.item.CloakItem;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.DyeableItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class CloakRenderer implements ArmorRenderer {

	public static final EntityModelLayer WIDE_LAYER =
		new EntityModelLayer(Contracts.id("cloak"), "main");
	public static final EntityModelLayer SLIM_LAYER =
		new EntityModelLayer(Contracts.id("cloak_slim"), "main");
	private static final Identifier TEXTURE =
		Contracts.id("textures/entity/armor/cloak.png");
	private static final Identifier TEXTURE_UP =
		Contracts.id("textures/entity/armor/cloak_up.png");

	private PlayerEntityModel<LivingEntity> wideModel;
	private PlayerEntityModel<LivingEntity> slimModel;

	public static TexturedModelData getTexturedModelData(Dilation dilation, boolean slim) {
		ModelData modelData = BipedEntityModel.getModelData(dilation, 0.0F);
		ModelPartData modelPartData = modelData.getRoot();
		float d = 0.25F;
		if (slim) {
			modelPartData.addChild("left_arm", ModelPartBuilder.create().uv(32, 48).cuboid(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, dilation), ModelTransform.pivot(5.0F, 2.5F, 0.0F));
			modelPartData.addChild("right_arm", ModelPartBuilder.create().uv(40, 16).cuboid(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, dilation), ModelTransform.pivot(-5.0F, 2.5F, 0.0F));
			modelPartData.addChild("left_sleeve", ModelPartBuilder.create().uv(48, 48).cuboid(-1.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, dilation.add(d)), ModelTransform.pivot(5.0F, 2.5F, 0.0F));
			modelPartData.addChild("right_sleeve", ModelPartBuilder.create().uv(40, 32).cuboid(-2.0F, -2.0F, -2.0F, 3.0F, 12.0F, 4.0F, dilation.add(d)), ModelTransform.pivot(-5.0F, 2.5F, 0.0F));
		} else {
			modelPartData.addChild("left_arm", ModelPartBuilder.create().uv(32, 48).cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
			modelPartData.addChild("left_sleeve", ModelPartBuilder.create().uv(48, 48).cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation.add(d)), ModelTransform.pivot(5.0F, 2.0F, 0.0F));
			modelPartData.addChild("right_sleeve", ModelPartBuilder.create().uv(40, 32).cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation.add(d)), ModelTransform.pivot(-5.0F, 2.0F, 0.0F));
		}

		modelPartData.addChild("left_leg", ModelPartBuilder.create().uv(16, 48).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
		modelPartData.addChild("left_pants", ModelPartBuilder.create().uv(0, 48).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation.add(d)), ModelTransform.pivot(1.9F, 12.0F, 0.0F));
		modelPartData.addChild("right_pants", ModelPartBuilder.create().uv(0, 32).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation.add(d)), ModelTransform.pivot(-1.9F, 12.0F, 0.0F));
		modelPartData.addChild("jacket", ModelPartBuilder.create().uv(16, 32).cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, dilation.add(d)), ModelTransform.NONE);

		modelPartData.addChild("ear", ModelPartBuilder.create(), ModelTransform.NONE);
		modelPartData.addChild("cloak", ModelPartBuilder.create(), ModelTransform.NONE);

		return TexturedModelData.of(modelData, 64, 64);
	}

	@Override
	public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, ItemStack stack,
					   LivingEntity entity, EquipmentSlot slot, int light, BipedEntityModel<LivingEntity> contextModel) {
		if (wideModel == null) {
			var loader = MinecraftClient.getInstance().getEntityModelLoader();
			wideModel = new PlayerEntityModel<>(loader.getModelPart(WIDE_LAYER), false);
			slimModel = new PlayerEntityModel<>(loader.getModelPart(SLIM_LAYER), true);
		}

		boolean slim = entity instanceof AbstractClientPlayerEntity player
			&& player.getModel().equals("slim");
		PlayerEntityModel<LivingEntity> model = slim ? slimModel : wideModel;

		contextModel.setAttributes(model);
		model.jacket.copyTransform(model.body);
		model.leftSleeve.copyTransform(model.leftArm);
		model.rightSleeve.copyTransform(model.rightArm);

		model.setVisible(false);
		model.body.visible = true;
		model.jacket.visible = true;
		model.leftArm.visible = true;
		model.leftSleeve.visible = true;
		model.rightArm.visible = true;
		model.rightSleeve.visible = true;
		model.head.visible = true;
		model.hat.visible = true;

		int color = stack.getItem() instanceof DyeableItem dyeable ? dyeable.getColor(stack) : 0xFFFFFF;
		float r = (color >> 16 & 255) / 255f;
		float g = (color >> 8 & 255) / 255f;
		float b = (color & 255) / 255f;

		VertexConsumer consumer = ItemRenderer.getArmorGlintConsumer(vertexConsumers,
			RenderLayer.getArmorCutoutNoCull(CloakItem.isUp(stack) ? TEXTURE_UP : TEXTURE),
			false, stack.hasGlint());

		model.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV, r, g, b, 1f);
	}
}
