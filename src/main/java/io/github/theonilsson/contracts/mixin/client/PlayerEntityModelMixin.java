package io.github.theonilsson.contracts.mixin.client;

import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin<T extends LivingEntity> extends BipedEntityModel<T> {

	@Shadow
	@Final
	public ModelPart leftSleeve;

	@Shadow
	@Final
	public ModelPart rightSleeve;

	public PlayerEntityModelMixin(ModelPart root) {
		super(root);
	}

	@Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	public void contracts$setAngles(T livingEntity, float f, float g, float h, float i, float j, CallbackInfo ci) {
		if (livingEntity instanceof PlayerEntity player) {
			ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(player);
			boolean isLeftArmLost = comp.getRemovedArms().contains(Arm.LEFT);
			boolean isRightArmLost = comp.getRemovedArms().contains(Arm.RIGHT);
			this.leftArm.visible = !isLeftArmLost;
			this.leftSleeve.visible = !isLeftArmLost;

			this.rightArm.visible = !isRightArmLost;
			this.rightSleeve.visible = !isRightArmLost;
		}
	}
}
