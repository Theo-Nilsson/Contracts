package io.github.theonilsson.contracts.recipe;

import com.google.gson.JsonObject;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import org.quiltmc.qsl.recipe.api.serializer.QuiltRecipeSerializer;

public class ShapedScientistRecipe extends ShapedRecipe implements ScientistRecipe {

	public static final RecipeSerializer<ShapedScientistRecipe> SERIALIZER =
		RecipeSerializer.register("contracts:scientist_shaped", new Serializer());

	public static void init() {}

	public ShapedScientistRecipe(Identifier id, String group, int width, int height, DefaultedList<Ingredient> input, ItemStack output) {
		super(id, group, width, height, input, output);
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return SERIALIZER;
	}

	private static ShapedScientistRecipe fromShapedRecipe(ShapedRecipe recipe) {
		return new ShapedScientistRecipe(
			recipe.getId(),
			recipe.getGroup(),
			recipe.getWidth(),
			recipe.getHeight(),
			recipe.getIngredients(),
			recipe.getOutput()
		);
	}

	public static class Serializer implements RecipeSerializer<ShapedScientistRecipe>, QuiltRecipeSerializer<ShapedScientistRecipe> {
		@Override
		public ShapedScientistRecipe read(Identifier id, JsonObject json) {
			return fromShapedRecipe(RecipeSerializer.SHAPED.read(id, json));
		}

		@Override
		public ShapedScientistRecipe read(Identifier id, PacketByteBuf buf) {
			return fromShapedRecipe(RecipeSerializer.SHAPED.read(id, buf));
		}

		@Override
		public void write(PacketByteBuf buf, ShapedScientistRecipe recipe) {
			RecipeSerializer.SHAPED.write(buf, recipe);
		}

		@SuppressWarnings("unchecked")
		@Override
		public JsonObject toJson(ShapedScientistRecipe recipe) {
			return ((QuiltRecipeSerializer<ShapedScientistRecipe>) (RecipeSerializer<?>) RecipeSerializer.SHAPED).toJson(recipe);
		}
	}
}
