package io.github.theonilsson.contracts.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import io.github.theonilsson.contracts.init.ContractsCurses;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HungerManager.class)
public abstract class HungerManagerMixin {

	@Unique
	private PlayerEntity contracts$cachedPlayer;

	@ModifyExpressionValue(method = "eat", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/FoodComponent;getHunger()I"))
	private int contracts$modifyHunger(int original, Item item, ItemStack stack) {
		if (contracts$cachedPlayer == null) return original;
		ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(contracts$cachedPlayer);
		boolean hasSalmonella = comp.getCurses().stream().anyMatch(curseInstance -> curseInstance.getCurse().equals(ContractsCurses.SALMONELLA));
		if (hasSalmonella) {
			float newHunger = (float) (original * 0.75);
			return (int) newHunger;
		}
		return original;
	}

	@ModifyExpressionValue(method = "eat", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/FoodComponent;getSaturationModifier()F"))
	private float contracts$modifySaturation(float original, Item item, ItemStack stack) {
		if (contracts$cachedPlayer == null) return original;
		ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(contracts$cachedPlayer);
		boolean hasSalmonella = comp.getCurses().stream().anyMatch(curseInstance -> curseInstance.getCurse().equals(ContractsCurses.SALMONELLA));
		if (hasSalmonella) {
			return (float) (original * 0.75);
		}
		return original;
	}

	@Inject(method = "update", at = @At("HEAD"))
	private void contracts$cachePlayer(PlayerEntity player, CallbackInfo ci) {
		this.contracts$cachedPlayer = player;
	}
}
