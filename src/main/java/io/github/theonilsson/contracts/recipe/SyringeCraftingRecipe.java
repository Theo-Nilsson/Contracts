package io.github.theonilsson.contracts.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import io.github.theonilsson.contracts.item.SyringeItem;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.ShapelessRecipe;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.registry.Registry;
import org.quiltmc.qsl.recipe.api.serializer.QuiltRecipeSerializer;

public class SyringeCraftingRecipe extends ShapelessRecipe implements ScientistRecipe {

	public static final RecipeSerializer<SyringeCraftingRecipe> SERIALIZER =
		RecipeSerializer.register("contracts:syringe_crafting", new Serializer());

	public static void init() {}

	private final StatusEffectInstance effect;

	public SyringeCraftingRecipe(Identifier id, String group, ItemStack output,
								 DefaultedList<Ingredient> input, StatusEffectInstance effect) {
		super(id, group, withEffect(output, effect), input);
		this.effect = effect;
	}

	private static ItemStack withEffect(ItemStack output, StatusEffectInstance effect) {
		ItemStack copy = output.copy();
		SyringeItem.setEffect(copy, new StatusEffectInstance(effect));
		return copy;
	}

	public StatusEffectInstance getEffect() {
		return effect;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return SERIALIZER;
	}

	public static class Serializer implements RecipeSerializer<SyringeCraftingRecipe>, QuiltRecipeSerializer<SyringeCraftingRecipe> {

		@Override
		public SyringeCraftingRecipe read(Identifier id, JsonObject json) {
			ShapelessRecipe base = RecipeSerializer.SHAPELESS.read(id, json);
			StatusEffectInstance effect = readEffect(JsonHelper.getObject(json, "effect"));
			return new SyringeCraftingRecipe(id, base.getGroup(), base.getOutput(), base.getIngredients(), effect);
		}

		@Override
		public SyringeCraftingRecipe read(Identifier id, PacketByteBuf buf) {
			ShapelessRecipe base = RecipeSerializer.SHAPELESS.read(id, buf);
			StatusEffect type = Registry.STATUS_EFFECT.get(buf.readIdentifier());
			int duration = buf.readVarInt();
			int amplifier = buf.readVarInt();
			return new SyringeCraftingRecipe(id, base.getGroup(), base.getOutput(), base.getIngredients(),
				new StatusEffectInstance(type, duration, amplifier));
		}

		@Override
		public void write(PacketByteBuf buf, SyringeCraftingRecipe recipe) {
			RecipeSerializer.SHAPELESS.write(buf, recipe);
			StatusEffectInstance e = recipe.getEffect();
			buf.writeIdentifier(Registry.STATUS_EFFECT.getId(e.getEffectType()));
			buf.writeVarInt(e.getDuration());
			buf.writeVarInt(e.getAmplifier());
		}

		@SuppressWarnings("unchecked")
		@Override
		public JsonObject toJson(SyringeCraftingRecipe recipe) {
			JsonObject json = ((QuiltRecipeSerializer<SyringeCraftingRecipe>) (RecipeSerializer<?>) RecipeSerializer.SHAPELESS).toJson(recipe);
			StatusEffectInstance e = recipe.getEffect();
			JsonObject effect = new JsonObject();
			effect.addProperty("id", Registry.STATUS_EFFECT.getId(e.getEffectType()).toString());
			effect.addProperty("duration", e.getDuration());
			effect.addProperty("amplifier", e.getAmplifier());
			json.add("effect", effect);
			return json;
		}

		private static StatusEffectInstance readEffect(JsonObject obj) {
			Identifier effectId = new Identifier(JsonHelper.getString(obj, "id"));
			StatusEffect type = Registry.STATUS_EFFECT.getOrEmpty(effectId)
				.orElseThrow(() -> new JsonSyntaxException("Unknown status effect '" + effectId + "'"));
			int duration = JsonHelper.getInt(obj, "duration");
			int amplifier = JsonHelper.getInt(obj, "amplifier", 0);
			return new StatusEffectInstance(type, duration, amplifier);
		}
	}
}
