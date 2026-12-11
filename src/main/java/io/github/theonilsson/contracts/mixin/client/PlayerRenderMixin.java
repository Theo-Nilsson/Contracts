package io.github.theonilsson.contracts.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerRenderMixin extends LivingEntityRenderer<AbstractClientPlayerEntity, EntityModel<AbstractClientPlayerEntity>> {

	@Unique
	private AbstractClientPlayerEntity contracts$plr;

	@Unique
	private ModelPart contracts$arm;

	@Unique
	private ModelPart contracts$sleeve;

	public PlayerRenderMixin(EntityRendererFactory.Context ctx, EntityModel<AbstractClientPlayerEntity> model, float shadowRadius) {
		super(ctx, model, shadowRadius);
	}

	@Inject(method = "renderArm", at = @At("HEAD"))
	private void contracts$catchPlayer(
		MatrixStack matrices,
		VertexConsumerProvider vertexConsumers,
		int light,
		AbstractClientPlayerEntity player,
		ModelPart arm,
		ModelPart sleeve,
		CallbackInfo ci
	) {
		this.contracts$plr = player;
		this.contracts$arm = arm;
		this.contracts$sleeve = sleeve;
	}

	@WrapOperation(
		method = "renderArm",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/model/ModelPart;render(Lnet/minecraft/client/util/math/MatrixStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"
		)
	)
	private void contracts$renderArm(
		ModelPart instance, MatrixStack matrices, VertexConsumer vertices, int light, int overlay, Operation<Void> original
	) {
		ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(this.contracts$plr);

		PlayerEntityModel<AbstractClientPlayerEntity> model =
			(PlayerEntityModel<AbstractClientPlayerEntity>) this.model;

		boolean isLeftArm = this.contracts$arm == model.leftArm;
		boolean isRightArm = this.contracts$arm == model.rightArm;

		if (isLeftArm && comp.getRemovedArms().contains(Arm.LEFT)) {
			return;
		}

		if (isRightArm && comp.getRemovedArms().contains(Arm.RIGHT)) {
			return;
		}

		instance.render(matrices, vertices, light, overlay);
	}
}
