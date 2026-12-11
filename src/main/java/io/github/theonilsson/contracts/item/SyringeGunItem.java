
package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.entity.SyringeProjectileEntity;
import io.github.theonilsson.contracts.init.ContractsItems;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public class SyringeGunItem extends RangedWeaponItem {

	private static final Predicate<ItemStack> SYRINGE_GUN_PROJECTILES = stack -> stack.isOf(ContractsItems.SYRINGE);
	private static final String LOADED_SYRINGE_KEY = "LoadedSyringe";

	public SyringeGunItem(Settings settings) {
		super(settings);
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return UseAction.CROSSBOW;
	}

	@Override
	public Predicate<ItemStack> getProjectiles() {
		return SYRINGE_GUN_PROJECTILES;
	}

	@Override
	public int getRange() {
		return 8;
	}

	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (!target.world.isClient()) {
			if (!hasSyringe(stack)) return false;
			StatusEffectInstance effect = SyringeItem.getEffect(getLoadedSyringe(stack));
			if (effect == null) return false;
			target.addStatusEffect(effect);
		}
		return true;
	}

	public static boolean hasSyringe(ItemStack gun) {
		return gun.getSubNbt(LOADED_SYRINGE_KEY) != null;
	}

	public static ItemStack getLoadedSyringe(ItemStack gun) {
		NbtCompound nbt = gun.getSubNbt(LOADED_SYRINGE_KEY);

		if (nbt == null) {
			return ItemStack.EMPTY;
		}

		return ItemStack.fromNbt(nbt);
	}

	private static boolean loadSyringe(
		ItemStack gun,
		PlayerEntity player
	) {
		if (hasSyringe(gun)) {
			return false;
		}

		for (int i = 0; i < player.getInventory().size(); i++) {
			ItemStack inventoryStack = player.getInventory().getStack(i);

			if (((SyringeGunItem) gun.getItem()).getProjectiles().test(inventoryStack)) {

				ItemStack syringe = inventoryStack.copy();
				syringe.setCount(1);

				gun.setSubNbt(
					LOADED_SYRINGE_KEY,
					syringe.writeNbt(new NbtCompound())
				);

				if (!player.isCreative()) {
					inventoryStack.decrement(1);
					player.getInventory().markDirty();
				}

				return true;
			}
		}

		return false;
	}

	@Override
	public TypedActionResult<ItemStack> use(
		World world,
		PlayerEntity user,
		Hand hand
	) {
		ItemStack gun = user.getStackInHand(hand);

		if (user.isSneaking()) {

			if (!world.isClient())
				if (loadSyringe(gun, user)) {
					return TypedActionResult.success(gun);
				}

			return TypedActionResult.fail(gun);
		} else {
			if (!hasSyringe(gun)) return TypedActionResult.fail(gun);

			if (!world.isClient()) {
				ItemStack syringe = getLoadedSyringe(gun);

				SyringeProjectileEntity projectile = new SyringeProjectileEntity(world, user);
				projectile.setSyringe(syringe);
				Vec3d dir = user.getRotationVec(1.0f);
				projectile.setVelocity(dir.x, dir.y, dir.z, 2.5f, 1.0f);
				world.spawnEntity(projectile);

				world.playSound(null, user.getX(), user.getY(), user.getZ(),
					SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0f, 1.5f);

				gun.removeSubNbt(LOADED_SYRINGE_KEY); // gun is empty again
			}

			user.getItemCooldownManager().set(this, 20);
			return TypedActionResult.success(gun, world.isClient());
		}
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		ItemStack syringe = getLoadedSyringe(stack);
		if (!SyringeItem.hasEffect(syringe)) return;
		StatusEffectInstance effect = SyringeItem.getEffect(syringe);
		MutableText text = Text.translatable(effect.getTranslationKey()).append(" " + (effect.getAmplifier() + 1) + " (" + effect.getDuration() / 20 + " ").append(Text.translatable("unit.seconds").append(")"));
		int color = effect.getEffectType().getColor();
		text.setStyle(text.getStyle().withColor(color));
		tooltip.add(Text.translatable("item.contracts.syringe_gun.loaded").formatted(Formatting.GRAY).append(text));
	}
}
