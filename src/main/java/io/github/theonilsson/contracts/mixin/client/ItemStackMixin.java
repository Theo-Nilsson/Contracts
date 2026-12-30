package io.github.theonilsson.contracts.mixin.client;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

	@Shadow
	public abstract NbtCompound getOrCreateNbt();

	@Inject(method = "getTooltip", at = @At("RETURN"))
	private void contracts$addSoulboundTooltip(PlayerEntity player, TooltipContext context, CallbackInfoReturnable<List<Text>> cir) {
		if (this.getOrCreateNbt().getBoolean("soulbound")) {
			cir.getReturnValue().add(Text.literal("Soulbound").formatted(Formatting.AQUA));
		}
	}
}
