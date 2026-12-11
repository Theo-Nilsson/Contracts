package io.github.theonilsson.contracts.mixin.client;

import io.github.theonilsson.contracts.init.ContractsItems;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public abstract class BipedEntityModelMixin<T extends LivingEntity> {

	@Shadow
	public BipedEntityModel.ArmPose leftArmPose;

	@Shadow
	public BipedEntityModel.ArmPose rightArmPose;

	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
	private void contracts$setBrutusArmPose(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
		if (!(entity instanceof PlayerEntity player)) {
			return;
		}

		Arm mainArm = player.getMainArm();
		if (player.getMainHandStack().isOf(ContractsItems.BRUTUS)
				&& (!player.isUsingItem() || player.getActiveHand() != Hand.MAIN_HAND)) {
			setArmPose(mainArm, BipedEntityModel.ArmPose.EMPTY);
		}
		if (player.getOffHandStack().isOf(ContractsItems.BRUTUS)
				&& (!player.isUsingItem() || player.getActiveHand() != Hand.OFF_HAND)) {
			setArmPose(mainArm.getOpposite(), BipedEntityModel.ArmPose.EMPTY);
		}
	}

	@Unique
	private void setArmPose(Arm arm, BipedEntityModel.ArmPose pose) {
		if (arm == Arm.LEFT) {
			this.leftArmPose = pose;
		} else {
			this.rightArmPose = pose;
		}
	}
}
