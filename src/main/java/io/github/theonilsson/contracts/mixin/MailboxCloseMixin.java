package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.component.world.MailboxesComponent;
import io.github.theonilsson.contracts.contract.Mailbox;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.LootableContainerBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChestBlockEntity.class, BarrelBlockEntity.class})
public abstract class MailboxCloseMixin {

	@Inject(method = "onClose", at = @At("TAIL"))
	private void contracts$onClose(PlayerEntity player, CallbackInfo ci) {
		LootableContainerBlockEntity source = (LootableContainerBlockEntity) (Object) this;
		World world = player.getWorld();
		if (world.isClient || world.getServer() == null) return;

		MailboxesComponent comp = MailboxesComponent.KEY.get(world);
		if (comp.getMailboxAt(source.getPos()) == null) return;

		for (int i = 0; i < source.size(); i++) {
			ItemStack stack = source.getStack(i);
			if (!stack.isOf(Items.BUNDLE) || !stack.hasCustomName()) continue;

			Mailbox mailbox = comp.getMailbox(stack.getName().getString());
			if (mailbox == null) continue;

			if (mailbox.world().equals(world.getRegistryKey()) && mailbox.pos().equals(source.getPos())) continue;

			World targetWorld = world.getServer().getWorld(mailbox.world());
			if (targetWorld == null) continue;

			BlockEntity be = targetWorld.getBlockEntity(mailbox.pos());
			if (!(be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity)) continue;

			if (contracts$insertIntoChest((LootableContainerBlockEntity) be, stack)) {
				stack.setCount(0);
			}
		}
	}

	@Unique
	private static boolean contracts$insertIntoChest(LootableContainerBlockEntity chest, ItemStack stack) {
		for (int slot = 0; slot < chest.size(); slot++) {
			if (chest.getStack(slot).isEmpty()) {
				chest.setStack(slot, stack.copy());
				chest.markDirty();
				return true;
			}
		}
		return false;
	}
}
