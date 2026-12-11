package io.github.theonilsson.contracts.nbt;

import net.minecraft.block.BlockState;
import net.minecraft.nbt.*;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContractsStructureLoader {

	public record BlockEntry(
		int x,
		int y,
		int z,
		BlockState state
	) {}

	public static List<BlockEntry> load(ResourceManager resourceManager, Identifier structureId) {
		List<BlockEntry> blockEntries = new ArrayList<>();

		try {
			Optional<Resource> resourceOpt = resourceManager.getResource(structureId);
			if (resourceOpt.isPresent()) {
				Resource resource = resourceOpt.get();
				NbtCompound nbt;

				try (InputStream stream = resource.open()) {
					nbt = NbtIo.readCompressed(stream);
				}

				NbtList palette = nbt.getList("palette", NbtElement.COMPOUND_TYPE);
				NbtList blocks = nbt.getList("blocks", NbtElement.COMPOUND_TYPE);

				List<BlockState> states = new ArrayList<>();

				for (NbtElement element : palette) {
					BlockState state = BlockState.CODEC
						.parse(NbtOps.INSTANCE, element)
						.result()
						.orElseThrow(IllegalStateException::new);
					states.add(state);
				}

				for (int i = 0; i < blocks.size(); i++) {
					NbtCompound block = blocks.getCompound(i);

					NbtList pos = block.getList("pos", NbtElement.INT_TYPE);
					int stateIndex = block.getInt("state");

					if (pos.size() != 3 ||
						stateIndex < 0 ||
						stateIndex >= states.size()) {
						continue;
					}

					blockEntries.add(new BlockEntry(
						pos.getInt(0),
						pos.getInt(1),
						pos.getInt(2),
						states.get(stateIndex)
					));
				}
			}
		} catch (Exception e) {
			throw new RuntimeException("Failed to load airship structure: " + structureId, e);
		}

		return blockEntries;
	}
}
