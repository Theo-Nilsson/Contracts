package io.github.theonilsson.contracts.component.item;

import dev.onyxstudios.cca.api.v3.item.ItemComponent;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ContractComponentImpl extends ItemComponent implements ContractComponent {

	public ContractComponentImpl(ItemStack stack) {
		super(stack);
	}

	@Override
	public @Nullable UUID getHolderUUID() {
		return getUuid("holder");
	}

	@Override
	public @Nullable UUID getSignerUUID() {
		return getUuid("signer");
	}

	@Override
	public void setHolderUUID(UUID uuid) {
		putUuid("holder", uuid);
	}

	@Override
	public void setSignerUUID(UUID uuid) {
		putUuid("signer", uuid);
	}
}
