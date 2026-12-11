package io.github.theonilsson.contracts.entity;

import io.github.theonilsson.contracts.init.ContractsEntities;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.item.BrutusDaggerItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FlyingItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public class BrutusDaggerEntity extends PersistentProjectileEntity implements FlyingItemEntity {

	private ItemStack itemStack;

	private static final String BOUND_KEY = "BoundId";
	private static final int RETURN_DELAY = 20;
	private static final double RETURN_SPEED = 3.0;

	private static final TrackedData<Boolean> RETURNING =
		DataTracker.registerData(BrutusDaggerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final TrackedData<Optional<UUID>> BOUND_ID =
		DataTracker.registerData(BrutusDaggerEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);

	private int idleTicks;

	private static final float HIT_DAMAGE = 6.0F;
	private boolean dealtDamage;

	public BrutusDaggerEntity(EntityType<? extends PersistentProjectileEntity> entityType, World world) {
		super(entityType, world);
		this.itemStack = ContractsItems.BRUTUS.getDefaultStack();
	}

	public BrutusDaggerEntity(World world, LivingEntity owner, ItemStack stack) {
		super(ContractsEntities.BRUTUS_DAGGER, owner, world);
		this.itemStack = stack;

		NbtCompound nbt = stack.getNbt();
		if (nbt != null && nbt.containsUuid(BOUND_KEY)) {
			dataTracker.set(BOUND_ID, Optional.of(nbt.getUuid(BOUND_KEY)));
		}
	}

	public boolean isReturning() {
		return dataTracker.get(RETURNING);
	}

	private boolean hasBoundId() {
		return dataTracker.get(BOUND_ID).isPresent();
	}

	@Override
	protected void initDataTracker() {
		super.initDataTracker();
		dataTracker.startTracking(RETURNING, false);
		dataTracker.startTracking(BOUND_ID, Optional.empty());
	}

	@Nullable
	private Entity getReturnTarget() {
		Optional<UUID> id = dataTracker.get(BOUND_ID);
		if (id.isPresent()) {
			PlayerEntity bound = world.getPlayerByUuid(id.get());
			if (bound != null && bound.isAlive() && !bound.isSpectator()) return bound;
		}
		Entity owner = getOwner();
		return owner != null && owner.isAlive() ? owner : null;
	}

	@Override
	public void tick() {
		if (!world.isClient && hasBoundId() && !isReturning()) {
			if (inGround || dealtDamage) idleTicks++;
			if (idleTicks >= RETURN_DELAY) {
				dataTracker.set(RETURNING, true);
				inGround = false;
				setNoClip(true);
			}
		}

		if (isReturning()) {
			Entity target = getReturnTarget();
			if (target == null) {
				if (!world.isClient) {
					if (pickupType == PickupPermission.ALLOWED) {
						dropStack(asItemStack(), 0.1F);
					}
					discard();
				}
			} else {
				Vec3d toTarget = target.getEyePos().subtract(getPos());
				setPos(getX(), getY() + toTarget.y * 0.015 * RETURN_SPEED, getZ());
				if (world.isClient) lastRenderY = getY();
				setVelocity(getVelocity().multiply(0.95).add(toTarget.normalize().multiply(0.05 * RETURN_SPEED)));
			}
		}

		super.tick();
	}

	@Override
	protected void onEntityHit(EntityHitResult hit) {
		Entity target = hit.getEntity();
		Entity owner = getOwner();

		dealtDamage = true;
		boolean damaged = target.damage(DamageSource.thrownProjectile(this, owner == null ? this : owner), HIT_DAMAGE);
		if (damaged && world instanceof ServerWorld serverWorld) {
			BrutusDaggerItem.spawnHitParticles(serverWorld, target);
		}

		setVelocity(getVelocity().multiply(-0.01, -0.1, -0.01));
		playSound(SoundEvents.ITEM_TRIDENT_HIT, 1.0F, 1.0F);
	}

	@Nullable
	@Override
	protected EntityHitResult getEntityCollision(Vec3d currentPosition, Vec3d nextPosition) {
		return dealtDamage ? null : super.getEntityCollision(currentPosition, nextPosition);
	}

	@Override
	protected ItemStack asItemStack() {
		return itemStack;
	}

	@Override
	public ItemStack getStack() {
		return itemStack;
	}

	public boolean isInGround() {
		return inGround;
	}

	@Override
	protected boolean tryPickup(PlayerEntity player) {
		Entity owner = getOwner();
		if (owner == null || !owner.getUuid().equals(player.getUuid())) return false;
		return super.tryPickup(player);
	}

	@Override
	public boolean shouldRender(double cameraX, double cameraY, double cameraZ) {
		return true;
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		this.itemStack = ItemStack.fromNbt(nbt.getCompound("brutus"));
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.put("brutus", this.itemStack.writeNbt(new NbtCompound()));
	}

	@Override
	public Packet<?> createSpawnPacket() {
		Entity owner = getOwner();
		return new EntitySpawnS2CPacket(this, owner == null ? 0 : owner.getId());
	}
}
