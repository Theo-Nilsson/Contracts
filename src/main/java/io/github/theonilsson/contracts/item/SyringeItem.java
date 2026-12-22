
package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.init.ContractsEffects;
import io.github.theonilsson.contracts.util.AdvancementHelper;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SyringeItem extends Item {

	private static final String EFFECT_KEY = "SyringeEffect";

	public SyringeItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		StatusEffectInstance effect = getEffect(stack);
		if (effect != null) {
			user.addStatusEffect(effect);
			user.damage(DamageSource.MAGIC, 2);
			if (effect.getEffectType() == ContractsEffects.ZOMBIFICATION) {
				if (world.getServer() != null) {
					if (AdvancementHelper.hasParentAchievement(world.getServer(), Contracts.id("apotheosis"), (ServerPlayerEntity) user))
						AdvancementHelper.grantAdvancement(world.getServer(), Contracts.id("apotheosis"), (ServerPlayerEntity) user);
				}
			}
			stack.decrement(1);
			return TypedActionResult.consume(stack);
		}
		return super.use(world, user, hand);
	}

	public static void setEffect(
		ItemStack stack,
		StatusEffectInstance effect
	) {
		NbtCompound effectNbt = effect.writeNbt(new NbtCompound());

		stack.setSubNbt(EFFECT_KEY, effectNbt);
	}

	public static StatusEffectInstance getEffect(ItemStack stack) {
		NbtCompound effectNbt = stack.getSubNbt(EFFECT_KEY);

		if (effectNbt == null) {
			return null;
		}

		return StatusEffectInstance.fromNbt(effectNbt);
	}

	public static boolean hasEffect(ItemStack stack) {
		return stack.getSubNbt(EFFECT_KEY) != null;
	}

	public static void clearEffect(ItemStack stack) {
		stack.removeSubNbt(EFFECT_KEY);
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		if (!hasEffect(stack)) return;
		StatusEffectInstance effect = getEffect(stack);
		MutableText text = Text.translatable(effect.getTranslationKey()).append(" " + (effect.getAmplifier() + 1) + " (" + effect.getDuration() / 20 + " ").append(Text.translatable("unit.seconds").append(")"));
		int color = effect.getEffectType().getColor();
		text.setStyle(text.getStyle().withColor(color));
		tooltip.add(text);
	}
}
