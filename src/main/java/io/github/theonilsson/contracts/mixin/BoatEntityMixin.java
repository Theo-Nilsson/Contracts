package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.init.ContractsEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(BoatEntity.class)
public abstract class BoatEntityMixin {

	@Shadow
	protected abstract int getMaxPassengers();

	@Inject(method = "tick", at = @At("TAIL"))
	private void contracts$mountCaptivePlayers(CallbackInfo ci) {
		BoatEntity boat = (BoatEntity) (Object) this;
		if (boat.world.isClient || boat.getPassengerList().size() >= this.getMaxPassengers()) {
			return;
		}

		contracts$ensureFreeDriver(boat);

		Box searchBox = boat.getBoundingBox().expand(0.2, -0.01, 0.2);
		List<Entity> nearbyEntities = boat.world.getOtherEntities(
				boat,
				searchBox,
				EntityPredicates.canBePushedBy(boat)
		);

		for (Entity entity : nearbyEntities) {
			if (entity instanceof PlayerEntity player
					&& contracts$isCaptive(player)
					&& !player.hasVehicle()
					&& player.getWidth() < boat.getWidth()
					&& boat.getPassengerList().size() < this.getMaxPassengers()) {
				player.startRiding(boat);
			}
		}
	}

	@Unique
	private static boolean contracts$isCaptive(Entity entity) {
		return entity instanceof PlayerEntity p && p.hasStatusEffect(ContractsEffects.CAPTIVITY);
	}

	@Inject(method = "getPrimaryPassenger", at = @At("RETURN"), cancellable = true)
	private void contracts$freePlayerDrives(CallbackInfoReturnable<Entity> cir) {
		Entity current = cir.getReturnValue();
		if (!contracts$isCaptive(current)) return;

		BoatEntity boat = (BoatEntity) (Object) this;
		for (Entity passenger : boat.getPassengerList()) {
			if (passenger instanceof PlayerEntity && !contracts$isCaptive(passenger)) {
				cir.setReturnValue(passenger);
				return;
			}
		}
	}

	@Unique
	private static void contracts$ensureFreeDriver(BoatEntity boat) {
		List<Entity> passengers = boat.getPassengerList();
		if (passengers.size() < 2) return;

		Entity first = passengers.get(0);
		if (!contracts$isCaptive(first)) return;

		boolean hasFreePlayer = passengers.stream()
			.anyMatch(e -> e instanceof PlayerEntity && !contracts$isCaptive(e));
		if (!hasFreePlayer) return;

		first.stopRiding();
		first.startRiding(boat, true);
	}
}
