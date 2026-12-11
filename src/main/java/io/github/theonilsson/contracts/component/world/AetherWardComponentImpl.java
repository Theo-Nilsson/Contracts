package io.github.theonilsson.contracts.component.world;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import io.github.theonilsson.contracts.contract.AetherWard;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AetherWardComponentImpl implements AetherWardComponent, AutoSyncedComponent {
	private final Map<BlockPos, AetherWard> blocks = new HashMap<>();

	@Override public @Nullable AetherWard getAetheredBlock(BlockPos pos) { return blocks.get(pos); }
	@Override public void setAetheredBlock(AetherWard block) { blocks.put(block.pos(), block); }
	@Override public void removeAetheredBlock(BlockPos pos) { blocks.remove(pos); }
	@Override public Map<BlockPos, AetherWard> getWards() { return blocks; }

	@Override
	public void readFromNbt(NbtCompound tag) {
		blocks.clear();
		NbtList blockList = tag.getList("Blocks", NbtCompound.COMPOUND_TYPE);
		for (int i = 0; i < blockList.size(); i++) {
			NbtCompound blockTag = blockList.getCompound(i);
			BlockPos pos = BlockPos.fromLong(blockTag.getLong("Pos"));
			UUID uuid = blockTag.getUuid("Uuid");
			blocks.put(pos, new AetherWard(pos, uuid));
		}
	}

	@Override
	public void writeToNbt(NbtCompound tag) {
		NbtList blockList = new NbtList();
		for (AetherWard block : blocks.values()) {
			NbtCompound blockTag = new NbtCompound();
			blockTag.putLong("Pos", block.pos().asLong());
			blockTag.putUuid("Uuid", block.owner());
			blockList.add(blockTag);
		}
		tag.put("Blocks", blockList);
	}
}
