package io.github.theonilsson.contracts.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import io.github.theonilsson.contracts.component.entity.RoleplayComponent;
import io.github.theonilsson.contracts.contract.ContractManager;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.item.SyringeItem;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class ContractsCommand {
	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(CommandManager.literal("contracts")
			.then(CommandManager.literal("contracts")
				.then(CommandManager.literal("amount").executes(ContractsCommand::amount)))
			.then(CommandManager.literal("curses")
				.then(CommandManager.literal("clear").executes(ContractsCommand::clearCurses)))
			.then(CommandManager.literal("max_hp")
				.then(CommandManager.literal("reset").executes(ContractsCommand::resetMaxHp)))
			.then(CommandManager.literal("arms")
				.then(CommandManager.literal("reset").executes(ContractsCommand::resetArms)))
			.then(CommandManager.literal("syringe")
				.then(CommandManager.literal("poison").executes(ContractsCommand::giveSyringe)))
			.then(CommandManager.literal("scientist")
				.then(CommandManager.argument("bool", BoolArgumentType.bool()).executes(ContractsCommand::setScientist)))
			.then(CommandManager.literal("nickname")
				.then(CommandManager.argument("name", StringArgumentType.string()).executes(ContractsCommand::nickname))));
	}

	private static int amount(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
		context.getSource().getPlayer().sendMessage(Text.literal("You are currently holding " + ContractManager.getSignedContracts(context.getSource().getWorld(), context.getSource().getPlayer().getUuid()) + " contracts"), false);
		return 0;
	}

	private static int clearCurses(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
		PlayerEntity player = context.getSource().getPlayer();
		ContractsPlayerComponent.KEY.get(player).clearCurses();
		ContractsPlayerComponent.KEY.sync(player);
		return 0;
	}

	private static int resetMaxHp(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
		PlayerEntity player = context.getSource().getPlayer();
		ContractsPlayerComponent.KEY.get(player).setMaxHealthLoss(0);
		ContractsPlayerComponent.KEY.sync(player);
		return 0;
	}

	private static int resetArms(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
		PlayerEntity player = context.getSource().getPlayer();
		ContractsPlayerComponent.KEY.get(player).clearRemovedArms();
		ContractsPlayerComponent.KEY.sync(player);
		return 0;
	}

	private static int giveSyringe(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
		PlayerEntity player = context.getSource().getPlayer();
		ItemStack stack = new ItemStack(ContractsItems.SYRINGE);
		SyringeItem.setEffect(stack, new StatusEffectInstance(StatusEffects.POISON, 200, 1));
		player.giveItemStack(stack);
		return 0;
	}

	private static int setScientist(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
		PlayerEntity player = context.getSource().getPlayer();
		boolean arg = BoolArgumentType.getBool(context, "bool");
		ContractsPlayerComponent.KEY.get(player).setScientist(arg);
		return 0;
	}

	private static int nickname(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
		ServerPlayerEntity player = context.getSource().getPlayer();
		String name = StringArgumentType.getString(context, "name");
		RoleplayComponent.KEY.get(player).setNickname(Text.literal(name));
		RoleplayComponent.KEY.sync(player);
		context.getSource().getServer().getPlayerManager().sendToAll(
			new PlayerListS2CPacket(PlayerListS2CPacket.Action.UPDATE_DISPLAY_NAME, player));
		return 0;
	}
}
