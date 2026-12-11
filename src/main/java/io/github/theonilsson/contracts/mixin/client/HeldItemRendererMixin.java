package io.github.theonilsson.contracts.mixin.client;

import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

	@Shadow
	@Final
	private MinecraftClient client;

	@Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
	public void contracts$renderFirstPersonItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
		ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(player);
		if (hand == Hand.MAIN_HAND && comp.getRemovedArms().contains(Arm.RIGHT)) {
			ci.cancel();
			return;
		}
		if (hand == Hand.OFF_HAND && comp.getRemovedArms().contains(Arm.LEFT)) {
			ci.cancel();
		}
	}

	@Inject(method = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformation$Mode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
	public void contracts$renderItem(LivingEntity entity, ItemStack stack, ModelTransformation.Mode renderMode, boolean leftHanded, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
		if (!(entity instanceof AbstractClientPlayerEntity player)) return;
		ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(player);
		if (renderMode == ModelTransformation.Mode.THIRD_PERSON_LEFT_HAND && comp.getRemovedArms().contains(Arm.LEFT)) {
			ci.cancel();
			return;
		}
		if (renderMode == ModelTransformation.Mode.THIRD_PERSON_RIGHT_HAND && comp.getRemovedArms().contains(Arm.RIGHT)) {
			ci.cancel();
		}
	}
}
