package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.component.entity.BoundStackComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInventory.class)
public abstract class PlayerInventoryMixin {

	@Shadow @Final public PlayerEntity player;

	@Inject(method = "dropAll", at = @At("HEAD"))
	private void contracts$removeBound(CallbackInfo ci) {
		BoundStackComponent comp = BoundStackComponent.KEY.get(player);
		if (comp.getId() == null) return;

		PlayerInventory inv = (PlayerInventory) (Object) this;
		for (int i = 0; i < inv.size(); i++) {
			ItemStack s = inv.getStack(i);
			if (s.hasNbt() && s.getNbt().containsUuid("BoundId")
				&& s.getNbt().getUuid("BoundId").equals(comp.getId())) {
				comp.set(s, comp.getId());
				comp.setPendingReturn(true);
				inv.setStack(i, ItemStack.EMPTY);
			}
		}
	}
}
