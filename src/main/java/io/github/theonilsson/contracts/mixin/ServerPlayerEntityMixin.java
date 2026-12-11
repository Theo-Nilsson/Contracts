package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.component.entity.RoleplayComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {

	@Inject(method = "getPlayerListName", at = @At("RETURN"), cancellable = true)
	public void contracts$getPlayerListName(CallbackInfoReturnable<Text> cir) {
		RoleplayComponent comp = RoleplayComponent.KEY.get((PlayerEntity)(Object) this);
		if (!comp.hasNickname()) return;
		cir.setReturnValue(comp.getFullName());
	}
}
