package io.github.theonilsson.contracts.entity;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.client.AirshipClientInput;
import io.github.theonilsson.contracts.world.AirshipSavedData;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.quiltmc.loader.api.minecraft.ClientOnly;

import java.util.ArrayList;
import java.util.List;

public class AirshipEntity extends Entity {

	// 7 columns along X (-15.4 to +15.4 -> 30.8 blocks)
	private static final double[] X_OFFSETS = { -13.2, -8.8, -4.4, 0.0, 4.4, 8.8, 13.2 };
	// 4 layers along Y (0.0 to 16.0 -> 16.0 blocks)
	private static final double[] Y_OFFSETS = { 0.0, 4.0, 8.0, 12.0 };
	// 3 rows along Z (-6.5 to +6.5 -> 13.0 blocks)
	private static final double[] Z_OFFSETS = { -4.3, 0.0, 4.3 };

	private static final BlockPos SEAT_POS = new BlockPos(5, 1, 6);
	private static final double SEAT_Y_OFFSET = 0.25;

	private static final double MAX_SPEED = 2.0;
	private static final double ACCEL = 0.075;
	private static final double DRAG = 0.96;
	private static final double LATERAL_DRAG = 0.6;
	private static final double VERTICAL_SPEED = 0.25;
	private static final float TURN_SPEED = 3.0f;

	private boolean inLeft, inRight, inForward, inBack, inUp, inDown;

	private int lerpSteps;
	private double lerpX, lerpY, lerpZ, lerpYaw, lerpPitch;

	private final List<PartEntry> parts = new ArrayList<>();
	private boolean partsSpawned = false;

	private record PartEntry(AirshipPartEntity entity, double offsetX, double offsetY, double offsetZ) {}

	public AirshipEntity(EntityType<?> type, World world) {
		super(type, world);
	}

	@Override
	public void tick() {
		super.tick();

		if (isLogicalSideForUpdatingMovement()) {
			lerpSteps = 0;
			if (world.isClient) {
				readInputs();
			}
			applyControls();
			move(MovementType.SELF, getVelocity());
		} else tickLerp();

		if (!this.getWorld().isClient() && this.getWorld() instanceof ServerWorld serverWorld) {
			if (!this.partsSpawned) {
				this.spawnParts();
				this.partsSpawned = true;
			}

			this.updatePartPositions();

			if (this.age % 20 == 0) {
				AirshipSavedData.get(serverWorld).setAirship(this.getUuid(), this.getBlockPos());
			}
		}
	}

	private void spawnParts() {
		for (double x : X_OFFSETS) {
			for (double y : Y_OFFSETS) {
				for (double z : Z_OFFSETS) {
					AirshipPartEntity part = new AirshipPartEntity(this, 4.4f, 4.0f);
					Vec3d pos = this.getPartWorldPos(x, y, z);
					part.refreshPositionAndAngles(pos.x, pos.y, pos.z, this.getYaw(), 0.0f);
					this.getWorld().spawnEntity(part);
					this.parts.add(new PartEntry(part, x, y, z));
				}
			}
		}
	}

	private void updatePartPositions() {
		for (PartEntry entry : this.parts) {
			AirshipPartEntity part = entry.entity();
			if (part == null || part.isRemoved()) continue;

			Vec3d pos = this.getPartWorldPos(entry.offsetX(), entry.offsetY(), entry.offsetZ());
			part.setPosition(pos.x, pos.y, pos.z);
		}
	}

	private Vec3d getPartWorldPos(double offsetX, double offsetY, double offsetZ) {
		Vec3d rotated = new Vec3d(offsetX, offsetY, offsetZ)
			.rotateY(-this.getYaw() * ((float) Math.PI / 180.0f));
		return new Vec3d(this.getX() + rotated.x, this.getY() + rotated.y, this.getZ() + rotated.z);
	}

	@Override
	public void remove(RemovalReason reason) {
		super.remove(reason);
		for (PartEntry entry : this.parts) {
			if (entry.entity() != null && !entry.entity().isRemoved()) {
				entry.entity().discard();
			}
		}
		this.parts.clear();
	}

	@Override
	public boolean isAttackable() {
		return false;
	}

	@Override
	public boolean collides() {
		return false;
	}

	@Override
	public boolean isCollidable() {
		return false;
	}

	@Override
	public boolean collidesWith(Entity other) {
		if (other instanceof AirshipPartEntity part && part.getParent() == this) {
			return false;
		}
		return super.collidesWith(other);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public ActionResult interact(PlayerEntity player, Hand hand) {
		if (this.getWorld().isClient()) {
			return ActionResult.SUCCESS;
		}

		ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
		RegistryKey<World> dimension = RegistryKey.of(
			Registry.WORLD_KEY,
			Contracts.id("cargo_ship")
		);

		ServerWorld serverWorld = serverPlayer.getServer().getWorld(dimension);
		if (serverWorld == null) return ActionResult.FAIL;

		serverPlayer.teleport(
			serverWorld,
			0.5, 120, 0.5,
			serverPlayer.getYaw(),
			serverPlayer.getPitch()
		);

		return ActionResult.CONSUME;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return this.getPassengerList().isEmpty();
	}

	@Override
	public void updatePassengerPosition(Entity passenger) {
		if (!this.hasPassenger(passenger)) {
			return;
		}

		double localX = (SEAT_POS.getX() + 0.5) - 15.5;
		double localY = SEAT_POS.getY() + SEAT_Y_OFFSET;
		double localZ = (SEAT_POS.getZ() + 0.5) - 6.5;

		float rad = (float) Math.toRadians(180.0F - this.getYaw());
		double cos = Math.cos(rad);
		double sin = Math.sin(rad);

		double worldOffsetX = localX * cos + localZ * sin;
		double worldOffsetZ = -localX * sin + localZ * cos;

		passenger.setPosition(
			this.getX() + worldOffsetX,
			this.getY() + localY + passenger.getHeightOffset(),
			this.getZ() + worldOffsetZ
		);
	}

	@Override
	public @Nullable Entity getPrimaryPassenger() {
		return getFirstPassenger();
	}

	@Override
	public boolean isLogicalSideForUpdatingMovement() {
		Entity rider = getPrimaryPassenger();
		if (rider instanceof PlayerEntity player) {
			return player.isMainPlayer();
		}
		return !this.world.isClient;
	}

	@Override
	protected void removePassenger(Entity passenger) {
		super.removePassenger(passenger);
		if (!this.getWorld().isClient()) {
			this.updatePartPositions();
			this.velocityDirty = true;
		}
	}

	@Override
	protected Box calculateBoundingBox() {
		return new Box(this.getX(), this.getY(), this.getZ(), this.getX(), this.getY(), this.getZ());
	}

	@Override
	public Box getVisibilityBoundingBox() {
		return new Box(
			this.getX() - 16.0,
			this.getY() - 1.0,
			this.getZ() - 16.0,
			this.getX() + 16.0,
			this.getY() + 17.0,
			this.getZ() + 16.0
		);
	}

	@Override
	public boolean shouldRender(double distance) {
		return distance < 65536.0;
	}

	@ClientOnly
	private void readInputs() {
		if (getPrimaryPassenger() instanceof ClientPlayerEntity) {
			AirshipClientInput.read(this);
		}
	}

	public void setInputs(boolean l, boolean r, boolean f, boolean b, boolean up, boolean down) {
		inLeft = l; inRight = r; inForward = f; inBack = b; inUp = up; inDown = down;
	}

	private void applyControls() {
		if (getPrimaryPassenger() == null) {
			inLeft = inRight = inForward = inBack = inUp = inDown = false;
		}

		float turn = 0;
		if (inLeft)  turn -= TURN_SPEED;
		if (inRight) turn += TURN_SPEED;
		setYaw(getYaw() + turn);

		if (turn != 0) {
			Entity rider = getPrimaryPassenger();
			if (rider != null) {
				rider.setYaw(rider.getYaw() + turn);
				rider.setHeadYaw(rider.getHeadYaw() + turn);
				if (rider instanceof LivingEntity living) {
					living.setBodyYaw(living.bodyYaw + turn);
				}
			}
		}

		Vec3d vel = getVelocity();
		double thrust = 0;
		if (inForward) thrust += ACCEL;
		if (inBack)    thrust -= ACCEL * 0.5;

		double yawRad = Math.toRadians(getYaw());
		double fx = Math.cos(yawRad);
		double fz = Math.sin(yawRad);

		double forwardSpeed = vel.x * fx + vel.z * fz;
		double sideSpeed    = vel.x * -fz + vel.z * fx;

		forwardSpeed += thrust;
		forwardSpeed *= DRAG;
		sideSpeed    *= LATERAL_DRAG;

		forwardSpeed = MathHelper.clamp(forwardSpeed, -MAX_SPEED * 0.5, MAX_SPEED);

		double nx = fx * forwardSpeed - fz * sideSpeed;
		double nz = fz * forwardSpeed + fx * sideSpeed;

		nx *= DRAG;
		nz *= DRAG;

		double hSpeed = Math.sqrt(nx * nx + nz * nz);
		if (hSpeed > MAX_SPEED) {
			nx *= MAX_SPEED / hSpeed;
			nz *= MAX_SPEED / hSpeed;
		}

		double ny = 0;
		if (inUp)   ny += VERTICAL_SPEED;
		if (inDown) ny -= VERTICAL_SPEED;
		ny = MathHelper.lerp(0.2, vel.y, ny);

		setVelocity(nx, ny, nz);
	}

	@Override
	public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int interpolationSteps, boolean interpolate) {
		lerpX = x; lerpY = y; lerpZ = z;
		lerpYaw = yaw; lerpPitch = pitch;
		lerpSteps = Math.max(interpolationSteps, 1);
	}

	private void tickLerp() {
		if (lerpSteps > 0) {
			double d = 1.0 / lerpSteps;
			double nx = getX() + (lerpX - getX()) * d;
			double ny = getY() + (lerpY - getY()) * d;
			double nz = getZ() + (lerpZ - getZ()) * d;
			setYaw(getYaw() + (float) MathHelper.wrapDegrees(lerpYaw - getYaw()) * (float) d);
			setPitch(getPitch() + (float) (lerpPitch - getPitch()) * (float) d);
			lerpSteps--;
			setPosition(nx, ny, nz);
			setRotation(getYaw(), getPitch());
		}
	}

	@Override
	protected void initDataTracker() {}

	@Override
	protected void readCustomDataFromNbt(NbtCompound nbt) {}

	@Override
	protected void writeCustomDataToNbt(NbtCompound nbt) {}

	@Override
	public Packet<?> createSpawnPacket() {
		return new EntitySpawnS2CPacket(this);
	}
}
