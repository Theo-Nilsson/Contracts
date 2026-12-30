package io.github.theonilsson.contracts.component.entity;

import dev.onyxstudios.cca.api.v3.component.Component;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import io.github.theonilsson.contracts.Contracts;
import net.minecraft.item.ItemStack;

public interface SoulboundComponent extends Component {

	ComponentKey<SoulboundComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("soulbound"), SoulboundComponent.class);

	void setStack(ItemStack stack);
	ItemStack getStack();
}
