package io.github.theonilsson.contracts.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.theonilsson.contracts.component.entity.DebuffComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.util.Arm;
import org.quiltmc.qsl.command.api.EnumArgumentType;

public class ContractsCommands {

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(CommandManager.literal("contracts")
			.then(CommandManager.literal("set")
				.then(CommandManager.literal("arm")
					.then(CommandManager.argument("side", EnumArgumentType.enumConstant(Arm.class))
						.then(CommandManager.literal("lost").executes(context -> setArmLost(context, true)))
						.then(CommandManager.literal("present").executes(context -> setArmLost(context, false)))))));
	}

	private static int setArmLost(CommandContext<ServerCommandSource> context, boolean lost) throws CommandSyntaxException {
		PlayerEntity player = context.getSource().getPlayer();
		if (player == null) return 0;
		DebuffComponent debuff = DebuffComponent.KEY.get(player);
		Arm arm = EnumArgumentType.getEnumConstant(context, "side", Arm.class);
		debuff.setArmRemoved(arm, lost);
		DebuffComponent.KEY.sync(player);
		return 1;
	}
}
