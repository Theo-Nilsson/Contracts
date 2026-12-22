package io.github.theonilsson.contracts.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.Ingredient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;

public abstract class AbstractCloakItem extends ArmorItem {

	public AbstractCloakItem(Settings settings) {
		super(new CloakArmorMaterial(), EquipmentSlot.CHEST, settings);
	}

	@Override
	public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
		if (world.isClient || !(entity instanceof PlayerEntity player)) return;
		if (player.getEquippedStack(EquipmentSlot.CHEST) != stack) return;

		ItemStack head = player.getEquippedStack(EquipmentSlot.HEAD);
		if (!head.isEmpty()) {
			player.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
			player.getInventory().offerOrDrop(head);
		}
	}

	static class CloakArmorMaterial implements ArmorMaterial {

		@Override
		public int getDurability(EquipmentSlot slot) {
			return 0;
		}

		@Override
		public int getProtectionAmount(EquipmentSlot slot) {
			return 0;
		}

		@Override
		public int getEnchantability() {
			return 15;
		}

		@Override
		public SoundEvent getEquipSound() {
			return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER;
		}

		@Override
		public Ingredient getRepairIngredient() {
			return null;
		}

		@Override
		public String getName() {
			return "cloak";
		}

		@Override
		public float getToughness() {
			return 0;
		}

		@Override
		public float getKnockbackResistance() {
			return 0;
		}
	}
}
