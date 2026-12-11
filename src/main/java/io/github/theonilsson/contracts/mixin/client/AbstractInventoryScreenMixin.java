package io.github.theonilsson.contracts.mixin.client;

import io.github.theonilsson.contracts.init.ContractsBlocks;
import io.github.theonilsson.contracts.init.ContractsEffects;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractInventoryScreen.class)
public abstract class AbstractInventoryScreenMixin<T extends ScreenHandler> extends HandledScreen<T> {

	public AbstractInventoryScreenMixin(T handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
	}

	@Inject(method = "drawStatusEffectSprites", at = @At("TAIL"))
	private void contracts$drawBlockIcons(MatrixStack matrices, int x, int height, Iterable<StatusEffectInstance> statusEffects, boolean wide, CallbackInfo ci) {
		int iconY = this.y;
		for (StatusEffectInstance inst : statusEffects) {
			if (inst.getEffectType() == ContractsEffects.CAPTIVITY) {
				MinecraftClient.getInstance().getItemRenderer()
					.renderGuiItemIcon(new ItemStack(ContractsBlocks.HEAVY_CORE), x + (wide ? 7 : 8), iconY + 8);
			}
			iconY += height;
		}
	}
}
