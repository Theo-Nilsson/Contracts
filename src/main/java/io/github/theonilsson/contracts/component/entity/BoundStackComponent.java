package io.github.theonilsson.contracts.component.entity;

import dev.onyxstudios.cca.api.v3.component.Component;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import io.github.theonilsson.contracts.Contracts;
import net.minecraft.item.ItemStack;

import java.util.UUID;

public interface BoundStackComponent extends Component {

	ComponentKey<BoundStackComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("bound_stack"), BoundStackComponent.class);

	boolean isPendingReturn();
	void setPendingReturn(boolean pending);

	ItemStack getStack();
	UUID getId();
	void set(ItemStack stack, UUID id);
}
