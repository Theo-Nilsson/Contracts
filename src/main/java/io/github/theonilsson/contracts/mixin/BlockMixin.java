package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.component.world.AetherWardComponent;
import io.github.theonilsson.contracts.component.world.MailboxesComponent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class BlockMixin {

	@Inject(method = "onBreak", at = @At("HEAD"))
	private void contracts$removeAetherWard(World world, BlockPos pos, BlockState state, PlayerEntity player, CallbackInfo ci) {
		AetherWardComponent ward = AetherWardComponent.KEY.get(world);
		if (ward.isWardAt(pos)) ward.removeWard(pos);
		AetherWardComponent.KEY.sync(world);
	}

	@Inject(method = "onBreak", at = @At("HEAD"))
	private void contracts$removeMailbox(World world, BlockPos pos, BlockState state, PlayerEntity player, CallbackInfo ci) {
		MailboxesComponent mailboxes = MailboxesComponent.KEY.get(world);
		if (mailboxes.getMailboxAt(pos) != null) mailboxes.removeMailbox(pos);
		MailboxesComponent.KEY.sync(world);
	}
}
