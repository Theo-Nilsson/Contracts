package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.component.world.AetherWardComponent;
import io.github.theonilsson.contracts.component.world.MailboxesComponent;
import io.github.theonilsson.contracts.contract.Mailbox;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.MutableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class BlockMixin {

	@Inject(method = "onBreak", at = @At("HEAD"))
	public void contracts$onBreak(World world, BlockPos pos, BlockState state, PlayerEntity player, CallbackInfo ci) {
		AetherWardComponent comp = AetherWardComponent.KEY.get(world);
		if (comp.getAetheredBlock(pos) != null) {
			comp.removeAetheredBlock(pos);
		}
		AetherWardComponent.KEY.sync(world);

		MailboxesComponent comp1 = MailboxesComponent.KEY.get(world);
		if (comp1.getMailboxAt(pos) != null) {
			comp1.removeMailbox(pos);
		}
		MailboxesComponent.KEY.sync(world);
	}
}
