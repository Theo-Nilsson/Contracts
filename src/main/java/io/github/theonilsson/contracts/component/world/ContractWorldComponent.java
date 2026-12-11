package io.github.theonilsson.contracts.component.world;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import io.github.theonilsson.contracts.Contracts;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ContractWorldComponent implements AutoSyncedComponent {

	public static final ComponentKey<ContractWorldComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("contract-world"), ContractWorldComponent.class);

	public ContractWorldComponent(World world) {}

	private final Map<UUID, Integer> signedContracts = new HashMap<>();

	public int getSignedContracts(UUID player) {
		return signedContracts.getOrDefault(player, 0);
	}

	public void addSignedContract(UUID player) {
		signedContracts.merge(player, 1, Integer::sum);
	}

	public void removeSignedContract(UUID player) {
		signedContracts.merge(player, -1, Integer::sum);
		if (signedContracts.get(player) <= 0) {
			signedContracts.remove(player);
		}
	}

	@Override
	public void readFromNbt(NbtCompound tag) {
		signedContracts.clear();
		NbtCompound contractsTag = tag.getCompound("signedContracts");
		for (String playerId : contractsTag.getKeys()) {
			try {
				signedContracts.put(UUID.fromString(playerId), contractsTag.getInt(playerId));
			} catch (IllegalArgumentException ignored) {
				// Ignore malformed player UUIDs.
			}
		}
	}

	@Override
	public void writeToNbt(NbtCompound tag) {
		NbtCompound contractsTag = new NbtCompound();
		for (Map.Entry<UUID, Integer> entry : signedContracts.entrySet()) {
			contractsTag.putInt(entry.getKey().toString(), entry.getValue());
		}
		tag.put("signedContracts", contractsTag);
	}
}
