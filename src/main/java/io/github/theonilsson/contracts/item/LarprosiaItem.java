package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.init.ContractsItems;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.registry.Registry;
import org.jetbrains.annotations.Nullable;

public class LarprosiaItem extends Item {

	public LarprosiaItem(Settings settings) {
		super(settings);
	}

	@Override
	public Text getName(ItemStack stack) {
		return Text.translatable(ContractsItems.AMBROSIA.getTranslationKey());
	}

	public static boolean isHolderEligible(PlayerEntity player) {
		return player.isCreative();
	}

	@Override
	public @Nullable FoodComponent getFoodComponent() {
		FoodComponent.Builder food = new FoodComponent.Builder();
		for (var effect : Registry.STATUS_EFFECT) {
			if (effect.getType() == StatusEffectType.HARMFUL) {
				food.statusEffect(new StatusEffectInstance(effect, 200), 1.0F);
			}
		}
		return food.alwaysEdible().snack().hunger(1).saturationModifier(0.1f).build();
	}
}
