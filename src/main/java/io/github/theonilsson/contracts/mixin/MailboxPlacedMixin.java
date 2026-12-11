package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.component.world.MailboxesComponent;
import io.github.theonilsson.contracts.contract.Mailbox;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChestBlock.class, BarrelBlock.class})
public abstract class MailboxPlacedMixin {

	@Inject(method = "onPlaced", at = @At("TAIL"))
	private void contracts$onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer,
									ItemStack itemStack, CallbackInfo ci) {
		if (world.isClient || !itemStack.hasCustomName()) return;

		MailboxesComponent mail = MailboxesComponent.KEY.get(world);
		mail.addMailbox(pos, new Mailbox(pos.toImmutable(), itemStack.getName().getString(), world.getRegistryKey()));
		MailboxesComponent.KEY.sync(world);
	}
}
