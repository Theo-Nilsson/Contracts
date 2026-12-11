package io.github.theonilsson.contracts.component.item;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.item.ItemComponent;
import io.github.theonilsson.contracts.Contracts;
import net.minecraft.item.ItemStack;

import java.util.UUID;

public class ContractComponent extends ItemComponent {

	public static final ComponentKey<ContractComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("contract"), ContractComponent.class);

	public ContractComponent(ItemStack stack) {
		super(stack);
	}

	public UUID getHolderUUID() {
		return getUuid("holder");
	}

	public void setHolderUUID(UUID uuid) {
		putUuid("holder", uuid);
	}

	public UUID getSignerUUID() {
		return getUuid("signer");
	}

	public void setSignerUUID(UUID uuid) {
		putUuid("signer", uuid);
	}

	public int getTeleportUses() {
		return getInt("teleportUses");
	}

	public void setTeleportUses(int uses) {
		putInt("teleportUses", uses);
	}
}
