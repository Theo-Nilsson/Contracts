package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import io.github.theonilsson.contracts.init.ContractsCurses;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerEntity.class)
public abstract class VillagerEntityMixin {

	@Shadow
	protected abstract void sayNo();

	@Inject(method = "beginTradeWith", at = @At("HEAD"), cancellable = true)
	public void contracts$beginTradeWith(PlayerEntity customer, CallbackInfo ci) {
		ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(customer);
		if (comp.getCurses().stream().anyMatch(curseInstance -> curseInstance.getCurse().equals(ContractsCurses.FORSAKEN))) {
			this.sayNo();
			customer.sendMessage(Text.translatable("error.contracts.forsaken"), true);
			ci.cancel();
		}
	}
}
