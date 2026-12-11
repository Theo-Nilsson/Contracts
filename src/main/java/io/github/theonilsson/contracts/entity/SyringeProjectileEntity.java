package io.github.theonilsson.contracts.entity;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.init.ContractsEntities;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.item.SyringeItem;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FlyingItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class SyringeProjectileEntity extends PersistentProjectileEntity implements FlyingItemEntity {
	private static final TrackedData<ItemStack> SYRINGE =
		DataTracker.registerData(SyringeProjectileEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);

	public SyringeProjectileEntity(EntityType<? extends SyringeProjectileEntity> type, World world) {
		super(type, world);
	}

	public SyringeProjectileEntity(World world, LivingEntity owner) {
		super(ContractsEntities.SYRINGE_PROJECTILE, owner, world);
		this.pickupType = PickupPermission.DISALLOWED; // can't be picked up
	}

	@Override
	protected void initDataTracker() {
		super.initDataTracker();
		dataTracker.startTracking(SYRINGE, ItemStack.EMPTY);
	}

	public void setSyringe(ItemStack stack) {
		dataTracker.set(SYRINGE, stack.copy());
	}

	private ItemStack getSyringe() {
		return dataTracker.get(SYRINGE);
	}

	@Override
	public ItemStack getStack() {
		ItemStack syringe = getSyringe();
		return syringe.isEmpty() ? new ItemStack(ContractsItems.SYRINGE) : syringe.copy();
	}

	@Override
	protected ItemStack asItemStack() {
		return getStack();
	}

	@Override
	protected void onBlockHit(BlockHitResult hitResult) {
		super.onBlockHit(hitResult);
		if (!world.isClient()) {
			discard();
		}
	}

	@Override
	protected void onHit(LivingEntity target) {
		super.onHit(target);
		if (world.isClient()) return;
		ItemStack syringe = getSyringe();
		if (!SyringeItem.hasEffect(syringe)) return;
		Contracts.LOGGER.info("{}", SyringeItem.getEffect(syringe));
		target.addStatusEffect(SyringeItem.getEffect(syringe));
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.put("Syringe", getSyringe().writeNbt(new NbtCompound()));
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		setSyringe(ItemStack.fromNbt(nbt.getCompound("Syringe")));
	}
}
