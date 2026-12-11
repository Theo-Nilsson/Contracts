package io.github.theonilsson.contracts.mixin.client;

import io.github.theonilsson.contracts.init.ContractsEffects;
import io.github.theonilsson.contracts.init.ContractsGameRules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {

	@Inject(method = "tick", at = @At("TAIL"))
	private void contracts$lockMovement(boolean slowDown, float f, CallbackInfo ci) {
		ClientPlayerEntity player = MinecraftClient.getInstance().player;
		if (player != null && player.hasStatusEffect(ContractsEffects.CAPTIVITY)) {
			if (player.getWorld().getGameRules().getBoolean(ContractsGameRules.DISABLE_CAPTIVITY)) return;
			Input input = (Input) (Object) this;
			input.pressingForward = false;
			input.pressingBack = false;
			input.pressingLeft = false;
			input.pressingRight = false;
			input.forwardMovement = 0;
			input.sidewaysMovement = 0;
			input.jumping = false;
			input.sneaking = false;
		}
	}
}
