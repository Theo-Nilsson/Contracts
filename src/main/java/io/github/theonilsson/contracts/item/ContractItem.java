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
import net.minecraft.item.SwordItem;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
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

	private static final int MAX_USES = 3;

	public ContractItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack itemStack = user.getStackInHand(hand);
		ContractComponent component = ContractComponent.KEY.get(itemStack);
		ItemStack offHandStack = user.getOffHandStack();
		if (offHandStack.isIn(ConventionalItemTags.SWORDS)) {
			if (!world.isClient()) {
				user.damage(DamageSource.MAGIC, 5);

				ItemStack soulContract = new ItemStack(ContractsItems.SOUL_CONTRACT);
				return TypedActionResult.success(soulContract);
			}
			return TypedActionResult.success(itemStack);
		}
		if (component.getHolderUUID() == null) {
			component.setHolderUUID(user.getUuid());
			return TypedActionResult.success(itemStack);
		}
		if (component.getSignerUUID() == null) {
			boolean allowSelfSigning = world.getGameRules().getBoolean(ContractsGameRules.ALLOW_SELF_SIGNING);
			if (!allowSelfSigning)
				if (component.getHolderUUID().equals(user.getUuid())) return TypedActionResult.fail(itemStack);
			if (!world.isClient()) {
				PacketByteBuf buf = PacketByteBufs.create();
				buf.writeEnumConstant(hand);
				ServerPlayNetworking.send((ServerPlayerEntity) user, ContractsPackets.OPEN_CONTRACT_SCREEN_ID, buf);
			}
			return TypedActionResult.success(itemStack);
		}
		if (world.isClient()) return super.use(world, user, hand);
		PlayerEntity holder = world.getPlayerByUuid(component.getHolderUUID());
		PlayerEntity signer = world.getPlayerByUuid(component.getSignerUUID());
		if (holder == null || signer == null) return TypedActionResult.fail(itemStack);
		if (!user.isSneaking()) {
			if (!user.getUuid().equals(holder.getUuid())) {}
			PacketByteBuf buf = PacketByteBufs.create();
			buf.writeEnumConstant(hand);
			ServerPlayNetworking.send((ServerPlayerEntity) user, ContractsPackets.OPEN_CONTRACT_BREAK_SCREEN_ID, buf);
		} else {
			if (!user.getUuid().equals(holder.getUuid())) return TypedActionResult.fail(itemStack);
			boolean infiniteTeleports = world.getGameRules().getBoolean(ContractsGameRules.INFINITE_CONTRACT_TELEPORTING);
			if (!infiniteTeleports) {
				if (component.getTeleportUses() >= MAX_USES) {
					return TypedActionResult.fail(itemStack);
				}
				component.setTeleportUses(component.getTeleportUses() + 1);
				holder.sendMessage(Text.translatable("item.contracts.contract.remaining_teleports", MAX_USES - component.getTeleportUses()), true);
			}
			PacketByteBuf buf = PacketByteBufs.create();
			buf.writeItemStack(holder.getStackInHand(hand));
			ServerPlayNetworking.send((ServerPlayerEntity) signer, ContractsPackets.SHOW_CONTRACT_FLASH_ID, buf);
			PacketByteBuf buf1 = PacketByteBufs.create();
			buf1.writeItemStack(holder.getStackInHand(hand));
			ServerPlayNetworking.send((ServerPlayerEntity) holder, ContractsPackets.SHOW_CONTRACT_FLASH_ID, buf1);
			signer.teleport(holder.getX(), holder.getY(), holder.getZ());
			return TypedActionResult.success(itemStack);
		}
		return super.use(world, user, hand);
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		if (world == null) return;
		ContractComponent component = ContractComponent.KEY.get(stack);
		if (component.getHolderUUID() != null) {
			PlayerEntity holder = world.getPlayerByUuid(component.getHolderUUID());
			if (holder != null) {
				tooltip.add(Text.literal("Holder: ").append(holder.getDisplayName()).formatted(Formatting.GRAY));
			}
		}
		if (component.getSignerUUID() != null) {
			PlayerEntity signer = world.getPlayerByUuid(component.getSignerUUID());
			if (signer != null) {
				tooltip.add(Text.literal("Signer: ").append(signer.getDisplayName()).formatted(Formatting.GRAY));
			}
		}
	}
}
