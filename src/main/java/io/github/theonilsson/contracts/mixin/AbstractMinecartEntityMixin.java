package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.init.ContractsEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(AbstractMinecartEntity.class)
public abstract class AbstractMinecartEntityMixin {

	@Inject(method = "tick", at = @At("TAIL"))
	private void contracts$mountCaptivePlayers(CallbackInfo ci) {
		AbstractMinecartEntity minecart = (AbstractMinecartEntity) (Object) this;
		if (minecart.world.isClient
				|| minecart.getMinecartType() != AbstractMinecartEntity.Type.RIDEABLE
				|| minecart.getVelocity().horizontalLengthSquared() <= 0.01
				|| minecart.hasPassengers()) {
			return;
		}

		Box searchBox = minecart.getBoundingBox().expand(0.2, 0.0, 0.2);
		List<Entity> nearbyEntities = minecart.world.getOtherEntities(
				minecart,
				searchBox,
				EntityPredicates.canBePushedBy(minecart)
		);

		for (Entity entity : nearbyEntities) {
			if (entity instanceof PlayerEntity player
					&& player.hasStatusEffect(ContractsEffects.CAPTIVITY)
					&& !player.hasVehicle()) {
				player.startRiding(minecart);
				break;
			}
		}
	}
}
