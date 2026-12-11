package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import io.github.theonilsson.contracts.init.ContractsCurses;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BedBlock.class)
public abstract class BedBlockMixin {

	@Inject(method = "onUse", at = @At("HEAD"), cancellable = true)
	public void contracts$onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit, CallbackInfoReturnable<ActionResult> cir) {
		ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(player);
		if (comp.getCurses().stream().anyMatch(curseInstance -> curseInstance.getCurse().equals(ContractsCurses.UNREST))) {
			player.sendMessage(Text.translatable("error.contracts.unrest"), false);
			cir.setReturnValue(ActionResult.FAIL);
		}
	}
}
