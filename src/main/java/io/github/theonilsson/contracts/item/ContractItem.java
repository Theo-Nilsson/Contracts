package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.component.item.ContractComponent;
import io.github.theonilsson.contracts.init.ContractsGameRules;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.fabricmc.fabric.api.tag.convention.v1.ConventionalItemTags;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.quiltmc.qsl.networking.api.PacketByteBufs;
import org.quiltmc.qsl.networking.api.ServerPlayNetworking;

import java.util.List;

public class ContractItem extends Item {

	public ContractItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		if (user.getMainHandStack().isIn(ConventionalItemTags.SWORDS) && user.getOffHandStack().isOf(ContractsItems.CONTRACT)) {
			user.getOffHandStack().decrement(1);
			user.setStackInHand(Hand.OFF_HAND, new ItemStack(ContractsItems.SOUL_CONTRACT));
			user.damage(DamageSource.MAGIC, 4);
			return TypedActionResult.success(user.getStackInHand(Hand.OFF_HAND));
		}

		ItemStack stack = user.getStackInHand(hand);
		ContractComponent contract = ContractComponent.KEY.getNullable(stack);
		if (contract == null) return TypedActionResult.fail(stack);
		if (world.isClient()) return TypedActionResult.pass(stack);

		if (contract.getHolderUUID() == null) {
			contract.setHolderUUID(user.getUuid());
			return TypedActionResult.success(stack);
		}
		if (contract.getSignerUUID() == null) {
			if (!world.getGameRules().getBoolean(ContractsGameRules.ALLOW_SELF_SIGNING) && user.getUuid().equals(contract.getHolderUUID())) return TypedActionResult.fail(stack);
			ServerPlayNetworking.send((ServerPlayerEntity) user, ContractsPackets.OPEN_CONFIRMATION_SCREEN, PacketByteBufs.create().writeEnumConstant(hand));
			return TypedActionResult.success(stack);
		}

		if (!user.getUuid().equals(contract.getHolderUUID())) return TypedActionResult.fail(stack);

		if (user.isSneaking()) {
			ServerPlayerEntity signer = ((ServerWorld) world).getServer().getPlayerManager().getPlayer(contract.getSignerUUID());
			if (signer == null) return TypedActionResult.fail(stack);
			signer.teleport((ServerWorld) world, user.getX(), user.getY(), user.getZ(), user.getYaw(), user.getPitch());

			ServerPlayNetworking.send((ServerPlayerEntity) user, ContractsPackets.SHOW_ITEM_FLASH, PacketByteBufs.create().writeItemStack(stack));
			ServerPlayNetworking.send(signer, ContractsPackets.SHOW_ITEM_FLASH, PacketByteBufs.create().writeItemStack(stack));
		} else {
			ServerPlayNetworking.send((ServerPlayerEntity) user, ContractsPackets.OPEN_BREAK_SCREEN, PacketByteBufs.create().writeEnumConstant(hand));
		}

		return TypedActionResult.success(stack);
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		ContractComponent contract = ContractComponent.KEY.get(stack);
		if (world == null) return;


		if (contract.getHolderUUID() == null) return;
		PlayerEntity holder = world.getPlayerByUuid(contract.getHolderUUID());
		if (holder != null) tooltip.add(Text.literal("Holder: %s".formatted(holder.getName().getString())).formatted(Formatting.GRAY));

		if (contract.getSignerUUID() == null) return;
		PlayerEntity signer = world.getPlayerByUuid(contract.getSignerUUID());
		if (signer != null) tooltip.add(Text.literal("Signer: %s".formatted(signer.getName().getString())).formatted(Formatting.GRAY));

		super.appendTooltip(stack, world, tooltip, context);
	}
}
