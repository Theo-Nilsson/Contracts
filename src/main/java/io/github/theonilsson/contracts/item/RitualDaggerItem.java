package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.init.ContractsEntityTags;
import io.github.theonilsson.contracts.init.ContractsItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.DefaultAttributeRegistry;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.random.RandomGenerator;
import net.minecraft.world.World;

import java.util.Optional;

public class RitualDaggerItem extends SwordItem {

	public RitualDaggerItem(ToolMaterial toolMaterial, Settings settings) {
		super(toolMaterial, (int) (0 - toolMaterial.getAttackDamage()), -1.6f, settings);
	}

	@SuppressWarnings("unchecked")
	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack daggerStack = user.getStackInHand(hand);
		if (world.isClient()) return TypedActionResult.fail(daggerStack);
		ItemStack soulStack = user.getStackInHand(Hand.OFF_HAND);
		if (!soulStack.isOf(ContractsItems.SOUL)) return TypedActionResult.pass(daggerStack);
		Optional<EntityType<?>> type = SoulItem.getEntity(soulStack);
		if (type.isEmpty()) return TypedActionResult.pass(daggerStack);
		Entity entity = type.get().create(world);
		if (!(entity instanceof LivingEntity)) return TypedActionResult.pass(daggerStack);
		DefaultAttributeContainer container = DefaultAttributeRegistry.get((EntityType<? extends LivingEntity>) type.get());
		double health = container.getValue(EntityAttributes.GENERIC_MAX_HEALTH);
		user.addStatusEffect(getEffect((float) health, world.getRandom()));
		soulStack.decrement(1);
		user.damage(DamageSource.MAGIC, 5);
		return TypedActionResult.consume(daggerStack);
	}

	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (target.world instanceof ServerWorld world) {
			if (target.getType().isIn(ContractsEntityTags.RITUAL_TRIBUTES) || (!(target instanceof PlayerEntity) && target.getHealth() <= target.getMaxHealth() / 10)) {
				BlockPos pos = target.getBlockPos();
				world.spawnParticles(
					ParticleTypes.SOUL,
					pos.getX() + 0.5,
					pos.getY() + 0.8,
					pos.getZ() + 0.5,
					2,
					0.15,
					0.2,
					0.15,
					0.01
				);
				attacker.addStatusEffect(getEffect(target.getMaxHealth(), world.getRandom()));
				target.kill();
			}
		}
		return super.postHit(stack, target, attacker);
	}

	private StatusEffectInstance getEffect(float targetMaxHp, RandomGenerator random) {
		StatusEffect[] effects = { StatusEffects.REGENERATION, StatusEffects.SPEED, StatusEffects.STRENGTH, StatusEffects.RESISTANCE, StatusEffects.HASTE };
		StatusEffect chosenEffect = effects[random.nextInt(effects.length)];
		int duration = (int) (targetMaxHp * 20);
		int amplifier = (int) (Math.min(3, targetMaxHp / 40));
		return new StatusEffectInstance(chosenEffect, duration, amplifier);
	}
}
