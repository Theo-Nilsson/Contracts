package io.github.theonilsson.contracts.entity;

import io.github.theonilsson.contracts.init.ContractsEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class AirshipPartEntity extends Entity {
	private static final TrackedData<Integer> PARENT_ID =
		DataTracker.registerData(AirshipPartEntity.class, TrackedDataHandlerRegistry.INTEGER);

	@Nullable
	private AirshipEntity parent;
	private EntityDimensions partDimensions;

	public AirshipPartEntity(EntityType<?> type, World world) {
		super(type, world);
		this.partDimensions = EntityDimensions.fixed(4.4f, 4.0f);
	}

	public AirshipPartEntity(AirshipEntity parent, float width, float height) {
		this(ContractsEntities.AIRSHIP_PART, parent.getWorld());
		this.parent = parent;
		this.dataTracker.set(PARENT_ID, parent.getId());
		this.partDimensions = EntityDimensions.fixed(width, height);
		this.calculateDimensions();
	}

	@Override
	protected void initDataTracker() {
		this.dataTracker.startTracking(PARENT_ID, -1);
	}

	@Nullable
	public AirshipEntity getParent() {
		if (this.parent != null) {
			return this.parent;
		}
		int id = this.dataTracker.get(PARENT_ID);
		if (id != -1) {
			Entity entity = this.getWorld().getEntityById(id);
			if (entity instanceof AirshipEntity airship) {
				this.parent = airship;
				return airship;
			}
		}
		return null;
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.getWorld().isClient() && (this.parent == null || this.parent.isRemoved())) {
			this.discard();
		}
	}

	@Override
	public ActionResult interact(PlayerEntity player, Hand hand) {
		AirshipEntity airship = this.getParent();
		if (airship != null) {
			return airship.interact(player, hand);
		}
		return ActionResult.PASS;
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		AirshipEntity airship = this.getParent();
		if (airship != null && !this.isInvulnerableTo(source)) {
			return airship.damage(source, amount);
		}
		return false;
	}

	@Override
	public boolean collides() {
		return true;
	}

	@Override
	public boolean isCollidable() {
		return true;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean shouldSave() {
		return false;
	}

	@Override
	public EntityDimensions getDimensions(EntityPose pose) {
		return this.partDimensions;
	}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {}

	@Override
	public Packet<?> createSpawnPacket() {
		return new EntitySpawnS2CPacket(this);
	}
}
