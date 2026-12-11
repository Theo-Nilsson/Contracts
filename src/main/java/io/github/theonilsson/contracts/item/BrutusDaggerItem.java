package io.github.theonilsson.contracts.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.jamieswhiteshirt.reachentityattributes.ReachEntityAttributes;
import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.entity.BrutusDaggerEntity;
import io.github.theonilsson.contracts.init.ContractsEnchantments;
import io.github.theonilsson.contracts.util.RaycastHelper;
import net.minecraft.block.BlockState;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.slot.Slot;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BrutusDaggerItem extends SwordItem {

	public static final String MELEE_KEY = "MeleeMode";

	private static final double BACKSTAB_THRESHOLD = 0.5;

	private final float baseAttackDamage;
	private final Multimap<EntityAttribute, EntityAttributeModifier> noDamageModifiers;

	public BrutusDaggerItem(ToolMaterial toolMaterial, int attackDamage, float attackSpeed, Settings settings) {
		super(toolMaterial, attackDamage, attackSpeed, settings);
		this.baseAttackDamage = attackDamage + toolMaterial.getAttackDamage();

		ImmutableMultimap.Builder<EntityAttribute, EntityAttributeModifier> builder = ImmutableMultimap.builder();
		builder.put(EntityAttributes.GENERIC_ATTACK_DAMAGE,
			new EntityAttributeModifier(ATTACK_DAMAGE_MODIFIER_ID, "Weapon modifier", -1.0, EntityAttributeModifier.Operation.ADDITION));
		builder.put(EntityAttributes.GENERIC_ATTACK_SPEED,
			new EntityAttributeModifier(ATTACK_SPEED_MODIFIER_ID, "Weapon modifier", attackSpeed, EntityAttributeModifier.Operation.ADDITION));
		this.noDamageModifiers = builder.build();
	}

	@Override
	public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, world, entity, slot, selected);
		NbtCompound tag = stack.getOrCreateNbt();
		if (!tag.contains(MELEE_KEY)) tag.putBoolean(MELEE_KEY, true);
	}

	public float getBaseAttackDamage() {
		return baseAttackDamage;
	}

	public static boolean isMeleeMode(ItemStack stack) {
		return stack.hasNbt() && stack.getNbt().getBoolean(MELEE_KEY);
	}

	private static boolean isBehind(LivingEntity attacker, Entity target) {
		Vec3d attackerLook = attacker.getRotationVec(1.0F);
		Vec3d targetLook = target.getRotationVec(1.0F);

		Vec3d a = new Vec3d(attackerLook.x, 0, attackerLook.z).normalize();
		Vec3d t = new Vec3d(targetLook.x, 0, targetLook.z).normalize();

		return a.dotProduct(t) > BACKSTAB_THRESHOLD;
	}

	@Override
	public boolean onClicked(ItemStack thisStack, ItemStack otherStack, Slot thisSlot, ClickType clickType, PlayerEntity player, StackReference cursorStackReference) {
		if (clickType != ClickType.RIGHT) return false;
		NbtCompound nbt = thisStack.getOrCreateNbt();
		nbt.putBoolean(MELEE_KEY, !nbt.getBoolean(MELEE_KEY));
		return true;
	}

	private static boolean canThrow(ItemStack stack) {
		return isMeleeMode(stack) && EnchantmentHelper.getLevel(ContractsEnchantments.THROWABLE, stack) > 0;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		NbtCompound nbt = stack.getOrCreateNbt();
		if (user.isSneaking())  {
			nbt.putBoolean(MELEE_KEY, !nbt.getBoolean(MELEE_KEY));
			return TypedActionResult.success(stack);
		}
		if (isMeleeMode(stack) && !canThrow(stack)) return TypedActionResult.pass(stack);
		user.setCurrentHand(hand);
		return TypedActionResult.consume(stack);
	}

	@Override
	public UseAction getUseAction(ItemStack stack) {
		return isMeleeMode(stack) && !canThrow(stack) ? UseAction.NONE : UseAction.SPEAR;
	}

	@Override
	public int getMaxUseTime(ItemStack stack) {
		return isMeleeMode(stack) && !canThrow(stack) ? 0 : 100;
	}

	@Override
	public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
		int chargedTicks = getMaxUseTime(stack) - remainingUseTicks;
		if (!world.isClient && chargedTicks >= 40) {
			if (canThrow(stack)) {
				throwDagger(world, user, stack);
			} else {
				dealDamage(world, user);
			}
		}
	}

	@Override
	public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
		if (world.isClient && remainingUseTicks == getMaxUseTime(stack) - 40) {
			user.playSound(SoundEvents.BLOCK_NOTE_BLOCK_CHIME, 1.0F, 1.0F);
		}
	}

	@Override
	public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
		if (canThrow(stack)) {
			throwDagger(world, user, stack);
		} else {
			dealDamage(world, user);
		}
		return super.finishUsing(stack, world, user);
	}

	private void throwDagger(World world, LivingEntity user, ItemStack stack) {
		if (world.isClient) return;

		ItemStack thrown = stack.copy();
		thrown.setCount(1);

		BrutusDaggerEntity dagger = new BrutusDaggerEntity(world, user, thrown);
		Vec3d look = user.getRotationVec(1.0F);
		dagger.setVelocity(look.x, look.y, look.z, 2.5F, 1.0F);
		Vec3d motion = user.getVelocity();
		dagger.setVelocity(dagger.getVelocity().add(motion.x, user.isOnGround() ? 0.0 : motion.y, motion.z));

		boolean creative = user instanceof PlayerEntity player && player.getAbilities().creativeMode;
		dagger.pickupType = creative
			? PersistentProjectileEntity.PickupPermission.CREATIVE_ONLY
			: PersistentProjectileEntity.PickupPermission.ALLOWED;

		world.spawnEntity(dagger);
		world.playSoundFromEntity(null, dagger, SoundEvents.ITEM_TRIDENT_THROW, SoundCategory.PLAYERS, 1.0F, 1.0F);

		if (!creative) stack.decrement(1);
	}

	private void dealDamage(World world, LivingEntity user) {
		if (world.isClient) return;
		EntityHitResult res = RaycastHelper.raycast(user, 1.5, entity -> true);
		world.playSoundFromEntity(null, user, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 3.0F, 1.0F);
		if (res == null) return;
		Entity hit = res.getEntity();
		if (isBehind(user, hit)) {
			boolean damaged = hit.damage(new EntityDamageSource("backstab", user).setBypassesArmor(), (float) (user.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) + getBaseAttackDamage() * 3));
			if (damaged && world instanceof ServerWorld serverWorld) spawnHitParticles(serverWorld, hit);
		}
	}

	public static void spawnHitParticles(ServerWorld world, Entity target) {
		world.spawnParticles(
			ParticleTypes.CRIT,
			target.getX(),
			target.getY() + target.getHeight() / 2.0,
			target.getZ(),
			8,
			0.25,
			0.25,
			0.25,
			0.05
		);
	}



	@Override
	public Multimap<EntityAttribute, EntityAttributeModifier> getAttributeModifiers(ItemStack stack, EquipmentSlot slot) {
		if (isMeleeMode(stack)) {
			return super.getAttributeModifiers(stack, slot);
		}
		return slot == EquipmentSlot.MAINHAND ? noDamageModifiers : super.getAttributeModifiers(stack, slot);
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		tooltip.add(isMeleeMode(stack) ? Text.translatable("grip.forward").formatted(Formatting.GOLD) : Text.translatable("grip.reverse").formatted(Formatting.DARK_RED));
	}
}
