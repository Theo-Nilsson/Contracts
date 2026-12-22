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
		dispatcher.register(CommandManager.literal("whenawa_seyoungboy").executes(context -> { context.getSource().getPlayer().sendMessage(Text.literal("When I was a young boy\n" +
			"My father took me into the city\n" +
			"To see a marching band\n" +
			"He said, \"Son, when you grow up\n" +
			"Would you be the savior of the broken\n" +
			"The beaten and the damned?\"\n" +
			"He said, \"Will you defeat them?\n" +
			"Your demons, and all the non-believers\n" +
			"The plans that they have made?\"\n" +
			"\"Because one day, I'll leave you a phantom\n" +
			"To lead you in the summer\n" +
			"To join the black parade\"\n" +
			"When I was a young boy\n" +
			"My father took me into the city\n" +
			"To see a marching band\n" +
			"He said, \"Son, when you grow up\n" +
			"Would you be the savior of the broken\n" +
			"The beaten and the damned?\"\n" +
			"Sometimes I get the feelin'\n" +
			"She's watchin' over me\n" +
			"And other times I feel like I should go\n" +
			"When through it all, the rise and fall\n" +
			"The bodies in the streets\n" +
			"And when you're gone, we want you all to know\n" +
			"We'll carry on, we'll carry on\n" +
			"And though you're dead and gone, believe me\n" +
			"Your memory will carry on, will carry on\n" +
			"And in my heart, I can't contain it\n" +
			"The anthem won't explain it\n" +
			"A world that sends you reelin'\n" +
			"From decimated dreams\n" +
			"Your misery and hate will kill us all\n" +
			"So paint it black and take it back\n" +
			"And let's shout it loud and clear\n" +
			"Defiant to the end, we hear the call\n" +
			"To carry on, we'll carry on\n" +
			"And though you're dead and gone, believe me\n" +
			"Your memory will carry on, will carry on\n" +
			"And though you're broken and defeated\n" +
			"Your weary widow marches\n" +
			"On and on, we carry through the fears\n" +
			"Oh, ah, ha\n" +
			"Disappointed faces of your peers\n" +
			"Oh, ah, ha\n" +
			"Take a look at me, 'cause I could not care at all\n" +
			"Do or die, you'll never make me\n" +
			"Because the world will never take my heart\n" +
			"Go and try, you'll never break me\n" +
			"We want it all, we wanna play this part\n" +
			"Won't explain or say I'm sorry\n" +
			"I'm unashamed, I'm gonna show my scars\n" +
			"Give a cheer for all the broken\n" +
			"Listen here, because it's who we are\n" +
			"Just a man, I'm not a hero\n" +
			"Just a boy, who had to sing this song\n" +
			"Just a man, I'm not a hero\n" +
			"I don't care\n" +
			"We'll carry on, we'll carry on\n" +
			"And though you're dead and gone, believe me\n" +
			"Your memory will carry on, you'll carry on\n" +
			"And though you're broken and defeated\n" +
			"Your weary widow marches on\n" +
			"Do or die, you'll never make me\n" +
			"Because the world will never take my heart\n" +
			"Go and try, you'll never break me\n" +
			"We want it all, we wanna play this part (we'll carry on)\n" +
			"Do or die, you'll never make me (we'll carry on)\n" +
			"Because the world will never take my heart (we'll carry on)\n" +
			"Go and try, you'll never break me (we'll carry on)\n" +
			"We want it all, we wanna play this part (we'll carry on!)"), false); return 0; } ));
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
