package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.component.item.ContractComponent;
import io.github.theonilsson.contracts.item.ContractedFood;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMixin {

	@Inject(
		method = "finishUsing",
		at = @At("HEAD")
	)
	private void signContract(
		ItemStack stack,
		World world,
		LivingEntity user,
		CallbackInfoReturnable<ItemStack> cir
	) {
		if (world.isClient || !(user instanceof PlayerEntity player)) {
			return;
		}

		if (!ContractedFood.hasContract(stack)) {
			return;
		}

		ItemStack contract = ContractedFood.getContract(stack);

		if (contract.isEmpty()) {
			return;
		}

		ContractComponent component =
			ContractComponent.KEY.get(contract);

		if (component.getHolderUUID() == null) {
			return;
		}

		if (component.getSignerUUID() != null) {
			return;
		}

		if (!world.getGameRules().getBoolean(
			io.github.theonilsson.contracts.init.ContractsGameRules.ALLOW_SELF_SIGNING
		) && component.getHolderUUID().equals(player.getUuid())) {
			return;
		}

		component.setSignerUUID(player.getUuid());

		ServerPlayerEntity holder =
			world.getServer().getPlayerManager()
				.getPlayer(component.getHolderUUID());

		if (holder != null) {
			ItemStack delivery = contract.copy();

			if (!holder.getInventory().insertStack(delivery)) {
				holder.dropItem(delivery, false);
			}
		}

		ContractedFood.removeContract(stack);
	}
}
