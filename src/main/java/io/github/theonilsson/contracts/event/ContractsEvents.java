package io.github.theonilsson.contracts.event;

import io.github.theonilsson.contracts.command.ContractsCommand;
import io.github.theonilsson.contracts.component.entity.BoundStackComponent;
import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import io.github.theonilsson.contracts.component.world.AetherWardComponent;
import io.github.theonilsson.contracts.contract.AetherWard;
import io.github.theonilsson.contracts.init.ContractsEffects;
import io.github.theonilsson.contracts.init.ContractsGameRules;
import io.github.theonilsson.contracts.parry.ParryManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.*;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import org.quiltmc.qsl.command.api.CommandRegistrationCallback;
import org.quiltmc.qsl.lifecycle.api.event.ServerTickEvents;
import org.quiltmc.qsl.lifecycle.api.event.ServerWorldTickEvents;
import org.quiltmc.qsl.networking.api.ServerPlayConnectionEvents;

public class ContractsEvents {

	public static void init() {
		CommandRegistrationCallback.EVENT.register((dispatcher, context, environment) -> {
			ContractsCommand.register(dispatcher);
		});
		ServerTickEvents.START.register((server) -> server.getPlayerManager().getPlayerList().forEach(player -> {
			ContractsPlayerComponent component = ContractsPlayerComponent.KEY.get(player);
			component.applyMaxHealthLoss();
			component.tickCurses();
		}));
		ServerWorldTickEvents.END.register((server, world) -> {
			ParryManager.tickAll(server);
			if (world.getTime() % 10 != 0) return;

			AetherWardComponent wards = AetherWardComponent.KEY.get(world);

			for (AetherWard ward : wards.getWards().values()) {
				BlockPos pos = ward.pos();

				if (!world.isChunkLoaded(pos)) return;
				if (!world.getBlockState(pos)
					.isOf(Blocks.SOUL_LANTERN)) {
					continue;
				}

				world.spawnParticles(
					ParticleTypes.SOUL,
					pos.getX() + 0.5,
					pos.getY() + 0.8,
					pos.getZ() + 0.5,
					2,
					0.15,
					0.2,
					0.15,
					0.01
				);
			}
		});

		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity player = handler.getPlayer();
			ContractsPlayerComponent.KEY.get(player).reapplyCurses();
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
			ParryManager.remove(handler.getPlayer());
		});
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			ContractsPlayerComponent.KEY.get(newPlayer).reapplyCurses();

			if (alive) return;
			BoundStackComponent comp = BoundStackComponent.KEY.get(newPlayer);
			if (!comp.isPendingReturn() || comp.getStack().isEmpty()) return;

			comp.setPendingReturn(false);
			newPlayer.getInventory().offerOrDrop(comp.getStack().copy());
			BoundStackComponent.KEY.sync(newPlayer);
		});

		UseItemCallback.EVENT.register((player, world, hand) -> {
			if (isArmLost(player, hand)) {
				return TypedActionResult.fail(player.getStackInHand(hand));
			}
			return TypedActionResult.pass(player.getStackInHand(hand));
		});
		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			if (isArmLost(player, hand)) {
				return ActionResult.FAIL;
			}
			return ActionResult.PASS;
		});
		AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
			if (isArmLost(player, hand)) {
				return ActionResult.FAIL;
			}
			return ActionResult.PASS;
		});
		UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (isArmLost(player, hand)) {
				return ActionResult.FAIL;
			}
			return ActionResult.PASS;
		});
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (isArmLost(player, hand)) {
				return ActionResult.FAIL;
			}
			return ActionResult.PASS;
		});

		AttackBlockCallback.EVENT.register((player, world, hand, pos, dir) ->
			player.hasStatusEffect(ContractsEffects.CAPTIVITY) && !world.getGameRules().getBoolean(ContractsGameRules.DISABLE_CAPTIVITY) ? ActionResult.FAIL : ActionResult.PASS);
		UseBlockCallback.EVENT.register((player, world, hand, hit) ->
			player.hasStatusEffect(ContractsEffects.CAPTIVITY) && !world.getGameRules().getBoolean(ContractsGameRules.DISABLE_CAPTIVITY) ? ActionResult.FAIL : ActionResult.PASS);
		UseItemCallback.EVENT.register((player, world, hand) ->
			player.hasStatusEffect(ContractsEffects.CAPTIVITY) && !world.getGameRules().getBoolean(ContractsGameRules.DISABLE_CAPTIVITY) ? TypedActionResult.fail(player.getStackInHand(hand)) : TypedActionResult.pass(player.getStackInHand(hand)));
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) ->
			player.hasStatusEffect(ContractsEffects.CAPTIVITY) && !world.getGameRules().getBoolean(ContractsGameRules.DISABLE_CAPTIVITY) ? ActionResult.FAIL : ActionResult.PASS);
		UseEntityCallback.EVENT.register((player, world, hand, entity, hit) ->
			player.hasStatusEffect(ContractsEffects.CAPTIVITY) && !world.getGameRules().getBoolean(ContractsGameRules.DISABLE_CAPTIVITY) ? ActionResult.FAIL : ActionResult.PASS);
	}

	private static boolean isArmLost(PlayerEntity player, Hand hand) {
		ContractsPlayerComponent comp = ContractsPlayerComponent.KEY.get(player);

		Arm arm = hand == Hand.MAIN_HAND
			? player.getMainArm()
			: player.getMainArm().getOpposite();

		return arm == Arm.LEFT
			? comp.getRemovedArms().contains(Arm.LEFT)
			: comp.getRemovedArms().contains(Arm.RIGHT);
	}
}
