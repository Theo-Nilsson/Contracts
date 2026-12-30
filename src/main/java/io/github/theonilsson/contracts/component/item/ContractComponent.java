package io.github.theonilsson.contracts.component.item;

import dev.onyxstudios.cca.api.v3.component.Component;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import io.github.theonilsson.contracts.Contracts;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public interface ContractComponent extends Component {

	ComponentKey<ContractComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("contract"), ContractComponent.class);

	@Nullable UUID getHolderUUID();
	@Nullable UUID getSignerUUID();
	void setHolderUUID(UUID uuid);
	void setSignerUUID(UUID uuid);
}
