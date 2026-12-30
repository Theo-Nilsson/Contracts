package io.github.theonilsson.contracts.component.world;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLong;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;

public class AetherWardComponentImpl implements AetherWardComponent, AutoSyncedComponent {

	private final Map<BlockPos, Boolean> wards = new HashMap<>();

	@Override
	public boolean isWardAt(BlockPos pos) {
		return wards.containsKey(pos) && wards.get(pos);
	}

	@Override
	public void setWardAt(BlockPos pos) {
		wards.put(pos, Boolean.TRUE);
	}

	@Override
	public void removeWard(BlockPos pos) {
		wards.remove(pos);
	}

	@Override
	public Map<BlockPos, Boolean> getWards() {
		return wards;
	}

	@Override
	public void readFromNbt(NbtCompound tag) {
		wards.clear();
		for (NbtElement element : tag.getList("wards", NbtElement.LONG_TYPE)) {
			NbtLong nbtLong = (NbtLong) element;
			wards.put(BlockPos.fromLong(nbtLong.longValue()), Boolean.TRUE);
		}
	}

	@Override
	public void writeToNbt(NbtCompound tag) {
		NbtList wardTag = new NbtList();
		for (BlockPos pos : wards.keySet()) {
			wardTag.add(NbtLong.of(pos.asLong()));
		}
		tag.put("wards", wardTag);
	}
}
