package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.component.entity.BoundStackComponent;
import io.github.theonilsson.contracts.init.ContractsEffects;
import io.github.theonilsson.contracts.init.ContractsPackets;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtString;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.quiltmc.qsl.networking.api.PacketByteBufs;
import org.quiltmc.qsl.networking.api.client.ClientPlayNetworking;

import java.util.List;
import java.util.UUID;

public class SoulContractItem extends Item {

	public SoulContractItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		if (!user.isSneaking()) return super.use(world, user, hand);
		ItemStack stack = user.getStackInHand(hand);
		NbtCompound nbt = stack.getOrCreateNbt();
		if (!nbt.contains("pos")) return super.use(world, user, hand);
		if (user.hasStatusEffect(ContractsEffects.SEVERANCE)) {
			user.sendMessage(Text.translatable("error.contracts.teleport"), true);
			return TypedActionResult.fail(stack);
		}
		int x = nbt.getCompound("pos").getInt("x");
		int y = nbt.getCompound("pos").getInt("y");
		int z = nbt.getCompound("pos").getInt("z");
		Identifier dimension = new Identifier(nbt.getCompound("pos").getString("dimension"));
		MinecraftServer server = world.getServer();
		if (server == null) return TypedActionResult.fail(stack);
		ServerWorld dimensionToTp = server.getWorld(RegistryKey.of(Registry.WORLD_KEY, dimension));
		((ServerPlayerEntity) user).teleport(dimensionToTp, x + 0.5, y + 1, z + 0.5, user.getPitch(), user.getYaw());
		stack.decrement(1);
		return TypedActionResult.success(stack);
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		World world = context.getWorld();
		Block block = world.getBlockState(context.getBlockPos()).getBlock();
		if (!block.equals(Blocks.LODESTONE)) return ActionResult.PASS;
		ItemStack stack = context.getStack();
		NbtCompound nbt = stack.getOrCreateNbt();
		NbtCompound pos = new NbtCompound();
		pos.put("x", NbtInt.of(context.getBlockPos().getX()));
		pos.put("y", NbtInt.of(context.getBlockPos().getY()));
		pos.put("z", NbtInt.of(context.getBlockPos().getZ()));
		pos.put("dimension", NbtString.of(world.getRegistryKey().getValue().toString()));
		nbt.put("pos", pos);
		if (context.getPlayer() != null) {
			PlayerEntity player = context.getPlayer();
			player.sendMessage(Text.translatable("item.contracts.soul_contract.bound"), true);
		}
		return ActionResult.SUCCESS;
	}

	@Override
	public boolean onClickedOnOther(ItemStack thisStack, Slot otherSlot, ClickType clickType, PlayerEntity player) {
		if (clickType != ClickType.RIGHT) return false;
		if (thisStack.getOrCreateNbt().contains("pos")) return false;
		ItemStack target = otherSlot.getStack();
		if (target.isStackable()) return false;

		UUID id = UUID.randomUUID();

		if (player.world.isClient()) {
			if (!player.isCreative()) return true; // survival: server does it, client just cancels vanilla
			target.getOrCreateNbt().putUuid("BoundId", id);
			thisStack.decrement(1);
			ClientPlayNetworking.send(ContractsPackets.CREATIVE_BIND_ID, PacketByteBufs.create()
				.writeUuid(id)
				.writeItemStack(target));
			return true;
		}

		target.getOrCreateNbt().putUuid("BoundId", id);
		BoundStackComponent.KEY.get(player).set(target, id);
		BoundStackComponent.KEY.sync(player);
		thisStack.decrement(1);
		return true;
	}

	@Override
	public boolean hasGlint(ItemStack stack) {
		return true;
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		tooltip.add(Text.literal("Soul").formatted(Formatting.AQUA));
		NbtCompound nbt = stack.getOrCreateNbt();
		if (nbt.contains("pos")) {
			tooltip.add(Text.translatable("item.contracts.soul_contract.desc").formatted(Formatting.DARK_GRAY));
		}
	}
}
