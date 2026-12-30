package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.component.entity.SoulboundComponent;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {

	@Inject(method = "onDeath", at = @At("HEAD"))
	private void contracts$catchSoulboundItem(DamageSource source, CallbackInfo ci) {
		ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
		for (ItemStack stack : player.getInventory().main) {
			if (stack.getOrCreateNbt().getBoolean("soulbound")) {
				SoulboundComponent soulbound = SoulboundComponent.KEY.get(player);
				soulbound.setStack(stack.copy());
				stack.decrement(1);
				break;
			}
		}
		for (ItemStack stack : player.getInventory().armor) {
			if (stack.getOrCreateNbt().getBoolean("soulbound")) {
				SoulboundComponent soulbound = SoulboundComponent.KEY.get(player);
				soulbound.setStack(stack.copy());
				stack.decrement(1);
				break;
			}
		}
	}

	@Inject(method = "onSpawn()V", at = @At("HEAD"))
	private void contracts$giveSoulboundStack(CallbackInfo ci) {
		ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
		SoulboundComponent soulbound = SoulboundComponent.KEY.get(player);
		if (soulbound.getStack() == null) return;
		player.getInventory().offerOrDrop(soulbound.getStack().copy());
		soulbound.setStack(ItemStack.EMPTY);
	}
}
