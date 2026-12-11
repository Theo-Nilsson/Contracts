package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import io.github.theonilsson.contracts.recipe.ScientistRecipe;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeType;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(CraftingScreenHandler.class)
public abstract class CraftingScreenHandlerMixin {

	@Inject(method = "updateResult", at = @At("TAIL"))
	private static void contracts$requireScientist(
		ScreenHandler handler,
		World world,
		PlayerEntity player,
		CraftingInventory craftingInventory,
		CraftingResultInventory resultInventory,
		CallbackInfo ci
	) {
		if (world.isClient() || ContractsPlayerComponent.KEY.get(player).isScientist()) {
			return;
		}

		Optional<CraftingRecipe> recipe = world.getRecipeManager()
			.getFirstMatch(RecipeType.CRAFTING, craftingInventory, world);
		if (recipe.isPresent() && recipe.get() instanceof ScientistRecipe) {
			resultInventory.setStack(0, ItemStack.EMPTY);
		}
	}
}
