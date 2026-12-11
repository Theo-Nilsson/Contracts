package io.github.theonilsson.contracts.mixin.client;

import com.google.common.collect.Ordering;
import io.github.theonilsson.contracts.init.ContractsBlocks;
import io.github.theonilsson.contracts.init.ContractsEffects;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

	@Shadow @Final private MinecraftClient client;
	@Shadow private int scaledWidth;

	@Inject(method = "renderStatusEffectOverlay", at = @At("TAIL"))
	private void contracts$drawBlockIcons(MatrixStack matrices, CallbackInfo ci) {
		ClientPlayerEntity player = client.player;
		if (player == null) return;

		int beneficial = 0, harmful = 0;
		for (StatusEffectInstance inst : Ordering.natural().reverse().sortedCopy(player.getStatusEffects())) {
			StatusEffect effect = inst.getEffectType();
			if (!inst.shouldShowIcon()) continue;

			int x = this.scaledWidth;
			int y = 1;
			if (client.isDemo()) y += 15;
			if (effect.isBeneficial()) { beneficial++; x -= 25 * beneficial; }
			else { harmful++; x -= 25 * harmful; y += 26; }

			if (effect == ContractsEffects.CAPTIVITY) {
				client.getItemRenderer().renderGuiItemIcon(new ItemStack(ContractsBlocks.HEAVY_CORE), x + 4, y + 4);
			}
		}
	}
}
