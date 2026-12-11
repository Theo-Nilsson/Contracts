package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.item.BrutusDaggerItem;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityDamageSource.class)
public abstract class EntityDamageSourceMixin {

	@Inject(method = "getDeathMessage", at = @At("HEAD"), cancellable = true)
	private void contracts$deathMessage(LivingEntity entity, CallbackInfoReturnable<Text> cir) {
		DamageSource self = (DamageSource) (Object) this;
		if (self.getAttacker() instanceof LivingEntity attacker
			&& attacker.getMainHandStack().getItem() instanceof BrutusDaggerItem) {
			cir.setReturnValue(Text.translatable("death.attack.contracts.brutus",
				entity.getDisplayName(), attacker.getDisplayName()));
		}
	}
}
