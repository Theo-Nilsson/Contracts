package io.github.theonilsson.contracts.mixin.client;

import io.github.theonilsson.contracts.init.ContractsEffects;
import io.github.theonilsson.contracts.init.ContractsGameRules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

	@Shadow public ClientPlayerEntity player;
	@Shadow @Final public GameOptions options;

	@Inject(method = "handleInputEvents", at = @At("HEAD"), cancellable = true)
	private void blockInputs(CallbackInfo ci) {
		if (player != null && player.hasStatusEffect(ContractsEffects.CAPTIVITY)) {
			if (player.getWorld().getGameRules().getBoolean(ContractsGameRules.DISABLE_CAPTIVITY)) return;
			while (options.attackKey.wasPressed()) {}
			while (options.useKey.wasPressed()) {}
			while (options.pickItemKey.wasPressed()) {}
			ci.cancel();
		}
	}
}
