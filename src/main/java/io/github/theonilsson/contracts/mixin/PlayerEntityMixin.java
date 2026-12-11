package io.github.theonilsson.contracts.mixin;

import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import io.github.theonilsson.contracts.component.entity.RoleplayComponent;
import io.github.theonilsson.contracts.component.world.AetherWardComponent;
import io.github.theonilsson.contracts.contract.CurseInstance;
import io.github.theonilsson.contracts.init.ContractsCurses;
import io.github.theonilsson.contracts.init.ContractsEffects;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.item.ElsewhereSwordItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.random.RandomGenerator;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

	@Shadow
	public abstract ItemStack getEquippedStack(EquipmentSlot slot);

	@Inject(method = "eatFood", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/HungerManager;eat(Lnet/minecraft/item/Item;Lnet/minecraft/item/ItemStack;)V"))
	public void contracts$eatFood(World world, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
		if (stack.isOf(Items.CHICKEN)) {
			ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get((PlayerEntity)(Object) this);
			RandomGenerator rng = world.getRandom();
			if (rng.nextInt(4) == 3) {
				comp.addCurse(new CurseInstance(ContractsCurses.SALMONELLA));
				((PlayerEntity)(Object) this).sendMessage(Text.translatable("consequence.contracts.random_curse.msg", ContractsCurses.SALMONELLA.getName().getString()), true);
			}
		}
	}

	@Inject(method = "canFoodHeal", at = @At("RETURN"), cancellable = true)
	public void contracts$noNaturalRegen(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(!ContractsPlayerComponent.KEY.get((PlayerEntity)(Object) this).getCurses().stream().anyMatch(curseInstance -> curseInstance.getCurse().equals(ContractsCurses.WITHERING)));
	}

	@Inject(method = "tick", at = @At("HEAD"))
	public void contracts$tick(CallbackInfo ci) {
		PlayerEntity player = (PlayerEntity)(Object) this;
		World world = player.world;

		if (world.isClient()) return;
		if (world.getTime() % 10 != 0) return;

		double radius = 16.0;
		double radiusSquared = radius * radius;

		AetherWardComponent wards = AetherWardComponent.KEY.get(world);

		boolean protectedByWard = wards.getWards().values().stream()
			.anyMatch(ward -> {
				BlockPos pos = ward.pos();

				if (!world.isChunkLoaded(pos)) return false;

				double distanceSquared = player.getPos().squaredDistanceTo(
					pos.getX() + 0.5,
					pos.getY() + 0.5,
					pos.getZ() + 0.5
				);
				return distanceSquared <= radiusSquared;
			});

		if (protectedByWard) {
			player.addStatusEffect(new StatusEffectInstance(ContractsEffects.SEVERANCE, 200, 0, false, false));
		}
	}

	@Inject(method = "attack", at = @At("HEAD"))
	public void contracts$attack(Entity target, CallbackInfo ci) {
		if (getEquippedStack(EquipmentSlot.MAINHAND).isOf(ContractsItems.ELSEWHERE_SWORD)) {
			ElsewhereSwordItem.teleportEntity(getEquippedStack(EquipmentSlot.MAINHAND), (PlayerEntity)(Object) this, true);
		}
	}

	@Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
	public void contracts$getDisplayName(CallbackInfoReturnable<Text> cir) {
		RoleplayComponent comp = RoleplayComponent.KEY.get((PlayerEntity)(Object) this);
		if (!comp.hasNickname()) return;
		cir.setReturnValue(comp.nickname());
	}
}
