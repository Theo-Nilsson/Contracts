package io.github.theonilsson.contracts.mixin;

import dev.emi.trinkets.api.TrinketComponent;
import dev.emi.trinkets.api.TrinketsApi;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.item.ElsewhereSwordItem;
import io.github.theonilsson.contracts.item.SoulItem;
import io.github.theonilsson.contracts.parry.ParryManager;
import io.github.theonilsson.contracts.parry.ParryState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ItemScatterer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

	@Shadow
	public abstract ItemStack getMainHandStack();

	@Inject(method = "tryAttack", at = @At("HEAD"))
	public void contracts$tryAttack(Entity target, CallbackInfoReturnable<Boolean> cir) {
		if ((LivingEntity)(Object) this instanceof PlayerEntity) return;
		if (this.getMainHandStack().isOf(ContractsItems.ELSEWHERE_SWORD)) {
			ElsewhereSwordItem.teleportEntity(this.getMainHandStack(), (LivingEntity)(Object) this, true);
		}
	}

	@Inject(method = "damage", at = @At("HEAD"), cancellable = true)
	private void contracts$handleParry(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		LivingEntity entity = (LivingEntity)(Object)this;

		if (source.getAttacker() instanceof LivingEntity living) {
			if (living.getMainHandStack().isOf(ContractsItems.ELSEWHERE_SWORD)) ElsewhereSwordItem.teleportEntity(living.getMainHandStack(), entity, false);
		}

		if (!(entity instanceof ServerPlayerEntity player)) return;

		ParryState state = ParryManager.get(player);

		if (!state.isParrying()) return;

		if (source.getAttacker() == null &&
			source.getSource() == null) return;

		state.successfulParry(player);
		source.getAttacker().damage(source, amount);
		cir.setReturnValue(false);
	}

	@Inject(method = "onDeath", at = @At("TAIL"))
	private void contracts$onDeath(DamageSource source, CallbackInfo ci) {
		Entity attacker = source.getAttacker();
		if (!(attacker instanceof LivingEntity living)) return;
		Optional<TrinketComponent> opt = TrinketsApi.getTrinketComponent(living);
		if (opt.isEmpty()) return;
		TrinketComponent comp = opt.get();
		comp.getEquipped(stack -> stack.isOf(ContractsItems.SOUL_CATCHER)).forEach(
			pair -> {
				LivingEntity entity = (LivingEntity)(Object)this;
				ItemStack stack = new ItemStack(ContractsItems.SOUL);
				SoulItem.setEntity(stack, entity.getType());
				ItemScatterer.spawn(entity.world, entity.getX(), entity.getY(), entity.getZ(), stack);
			}
		);
	}
}
