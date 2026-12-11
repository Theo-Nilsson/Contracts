package io.github.theonilsson.contracts.recipe;

import com.google.gson.JsonObject;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.item.SyringeItem;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.potion.PotionUtil;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.ShapelessRecipe;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;
import org.quiltmc.qsl.recipe.api.serializer.QuiltRecipeSerializer;

import java.util.List;

public class SyringeMixingRecipe extends ShapelessRecipe implements ScientistRecipe {

	public static final RecipeSerializer<SyringeMixingRecipe> SERIALIZER =
		RecipeSerializer.register("contracts:syringe_mixing", new Serializer());

	public static void init() {}

	public SyringeMixingRecipe(Identifier id, String group, ItemStack output, DefaultedList<Ingredient> input) {
		super(id, group, output, input);
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return SERIALIZER;
	}

	@Override
	public boolean matches(CraftingInventory inventory, World world) {
		if (!super.matches(inventory, world)) {
			return false;
		}

		boolean hasSyringe = false;
		boolean hasPotionWithEffect = false;
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			if (stack.isOf(ContractsItems.SYRINGE)) {
				hasSyringe = true;
			} else if (stack.getItem() instanceof PotionItem
				&& !PotionUtil.getPotionEffects(stack).isEmpty()) {
				hasPotionWithEffect = true;
			}
		}
		return hasSyringe && hasPotionWithEffect;
	}

	@Override
	public ItemStack craft(CraftingInventory inventory) {
		ItemStack result = super.craft(inventory);
		for (int i = 0; i < inventory.size(); i++) {
			ItemStack stack = inventory.getStack(i);
			if (stack.getItem() instanceof PotionItem) {
				List<StatusEffectInstance> effects = PotionUtil.getPotionEffects(stack);
				if (!effects.isEmpty()) {
					SyringeItem.setEffect(result, effects.get(0));
					return result;
				}
			}
		}
		return ItemStack.EMPTY;
	}

	private static SyringeMixingRecipe fromShapelessRecipe(ShapelessRecipe recipe) {
		return new SyringeMixingRecipe(
			recipe.getId(),
			recipe.getGroup(),
			recipe.getOutput(),
			recipe.getIngredients()
		);
	}

	public static class Serializer implements RecipeSerializer<SyringeMixingRecipe>, QuiltRecipeSerializer<SyringeMixingRecipe> {
		@Override
		public SyringeMixingRecipe read(Identifier id, JsonObject json) {
			return fromShapelessRecipe(RecipeSerializer.SHAPELESS.read(id, json));
		}

		@Override
		public SyringeMixingRecipe read(Identifier id, PacketByteBuf buf) {
			return fromShapelessRecipe(RecipeSerializer.SHAPELESS.read(id, buf));
		}

		@Override
		public void write(PacketByteBuf buf, SyringeMixingRecipe recipe) {
			RecipeSerializer.SHAPELESS.write(buf, recipe);
		}

		@SuppressWarnings("unchecked")
		@Override
		public JsonObject toJson(SyringeMixingRecipe recipe) {
			return ((QuiltRecipeSerializer<SyringeMixingRecipe>) (RecipeSerializer<?>) RecipeSerializer.SHAPELESS).toJson(recipe);
		}
	}
}
