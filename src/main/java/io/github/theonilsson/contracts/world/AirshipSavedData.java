package io.github.theonilsson.contracts.world;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class AirshipSavedData extends PersistentState {

	@Nullable
	private UUID airshipUuid;
	@Nullable
	private BlockPos lastKnownPos;

	public static AirshipSavedData get(ServerWorld overworld) {
		return overworld.getPersistentStateManager().getOrCreate(
			AirshipSavedData::fromNbt,
			AirshipSavedData::new,
			"contracts_airship"
		);
	}

	public void setAirship(UUID uuid, BlockPos pos) {
		this.airshipUuid = uuid;
		this.lastKnownPos = pos;
		this.markDirty();
	}

	@Nullable
	public UUID getAirshipUuid() {
		return this.airshipUuid;
	}

	@Nullable
	public BlockPos getLastKnownPos() {
		return this.lastKnownPos;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		if (this.airshipUuid != null) {
			nbt.putUuid("AirshipUuid", this.airshipUuid);
		}
		if (this.lastKnownPos != null) {
			nbt.putLong("LastKnownPos", this.lastKnownPos.asLong());
		}
		return nbt;
	}

	public static AirshipSavedData fromNbt(NbtCompound nbt) {
		AirshipSavedData data = new AirshipSavedData();
		if (nbt.containsUuid("AirshipUuid")) {
			data.airshipUuid = nbt.getUuid("AirshipUuid");
		}
		if (nbt.contains("LastKnownPos")) {
			data.lastKnownPos = BlockPos.fromLong(nbt.getLong("LastKnownPos"));
		}
		return data;
	}
}
