package io.github.theonilsson.contracts.component.entity;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class BoundStackComponentImpl implements BoundStackComponent, AutoSyncedComponent {

	private boolean pendingReturn;

	private ItemStack stack = ItemStack.EMPTY;
	private UUID id;

	@Override public boolean isPendingReturn() { return pendingReturn; }
	@Override public void setPendingReturn(boolean pending) { this.pendingReturn = pending; }

	@Override public ItemStack getStack() { return stack; }
	@Override public UUID getId() { return id; }
	@Override public void set(ItemStack stack, UUID id) { this.stack = stack.copy(); this.id = id; }

	@Override
	public void readFromNbt(NbtCompound tag) {
		stack = tag.contains("Stack") ? ItemStack.fromNbt(tag.getCompound("Stack")) : ItemStack.EMPTY;
		id = tag.containsUuid("Id") ? tag.getUuid("Id") : null;
		pendingReturn = tag.getBoolean("PendingReturn");
	}

	@Override
	public void writeToNbt(@NotNull NbtCompound tag) {
		if (!stack.isEmpty()) tag.put("Stack", stack.writeNbt(new NbtCompound()));
		if (id != null) tag.putUuid("Id", id);
		tag.putBoolean("PendingReturn", pendingReturn);
	}
}
