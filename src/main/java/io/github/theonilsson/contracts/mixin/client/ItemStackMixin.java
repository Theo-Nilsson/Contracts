package io.github.theonilsson.contracts.mixin.client;

import io.github.theonilsson.contracts.component.entity.BoundStackComponent;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.item.LarprosiaItem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

	@Shadow
	public abstract boolean hasNbt();

	@Shadow
	@Nullable
	public abstract NbtCompound getNbt();

	@Inject(method = "getName", at = @At("RETURN"), cancellable = true)
	private void contracts$renameLarprosiaForCreativePlayer(CallbackInfoReturnable<Text> cir) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (((ItemStack) (Object) this).getItem() == ContractsItems.LARPROSIA
			&& client.player != null && LarprosiaItem.isHolderEligible(client.player)) {
			cir.setReturnValue(Text.literal("Larprosia"));
		}
	}

	@Inject(method = "getTooltip", at = @At("RETURN"))
	public void contracts$getTooltip(PlayerEntity player, TooltipContext context, CallbackInfoReturnable<List<Text>> cir) {
		if (this.hasNbt() && this.getNbt().containsUuid("BoundId")
			&& this.getNbt().getUuid("BoundId").equals(BoundStackComponent.KEY.get(player).getId())) {
			cir.getReturnValue().add(Text.literal("Soulbound").formatted(Formatting.AQUA));
		}
	}
}
