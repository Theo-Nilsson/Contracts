package io.github.theonilsson.contracts.event;

import io.github.theonilsson.contracts.command.ContractsCommands;
import io.github.theonilsson.contracts.component.entity.DebuffComponent;
import io.github.theonilsson.contracts.component.world.AetherWardComponent;
import io.github.theonilsson.contracts.init.ContractsEffects;
import io.github.theonilsson.contracts.loot.ContractsLoot;
import net.fabricmc.fabric.api.event.player.*;
import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.quiltmc.qsl.command.api.CommandRegistrationCallback;
import org.quiltmc.qsl.entity_events.api.ServerEntityTickCallback;
import org.quiltmc.qsl.lifecycle.api.event.ServerWorldTickEvents;

public class ContractsEvents {

	@SuppressWarnings("deprecation")
	public static void init() {
		ServerEntityTickCallback.EVENT.register((entity, isPassengerTick) -> {
			if (!(entity instanceof PlayerEntity player)) return;
			DebuffComponent debuff = DebuffComponent.KEY.get(player);
			debuff.applyHpLoss();
		});

		ServerWorldTickEvents.END.register((server, world) -> {
			if (world.getTime() % 10 != 0) return;

			var wards = AetherWardComponent.KEY.get(world).getWards().keySet();
			if (wards.isEmpty()) return;

			for (ServerPlayerEntity player : world.getPlayers()) {
				for (BlockPos pos : wards) {
					if (pos.getSquaredDistanceToCenter(player.getX(), player.getY(), player.getZ()) <= 8 * 8) {
						player.addStatusEffect(new StatusEffectInstance(ContractsEffects.SEVERANCE, 200));
						break;
					}
				}
			}
		});

		ServerWorldTickEvents.END.register((server, world) -> {
			if (world.getTime() % 10 != 0) return;

			var wards = AetherWardComponent.KEY.get(world).getWards().keySet();
			if (wards.isEmpty()) return;

			for (BlockPos pos : wards) {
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

		/* Start arm removed section  */
		UseItemCallback.EVENT.register((player, world, hand) -> {
			DebuffComponent debuff = DebuffComponent.KEY.get(player);
			if (debuff.isArmRemoved(hand)) {
				return TypedActionResult.fail(player.getStackInHand(hand));
			}
			return TypedActionResult.pass(player.getStackInHand(hand));
		});
		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			DebuffComponent debuff = DebuffComponent.KEY.get(player);
			if (debuff.isArmRemoved(hand)) {
				return ActionResult.FAIL;
			}
			return ActionResult.PASS;
		});
		AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
			DebuffComponent debuff = DebuffComponent.KEY.get(player);
			if (debuff.isArmRemoved(hand)) {
				return ActionResult.FAIL;
			}
			return ActionResult.PASS;
		});
		UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			DebuffComponent debuff = DebuffComponent.KEY.get(player);
			if (debuff.isArmRemoved(hand)) {
				return ActionResult.FAIL;
			}
			return ActionResult.PASS;
		});
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			DebuffComponent debuff = DebuffComponent.KEY.get(player);
			if (debuff.isArmRemoved(hand)) {
				return ActionResult.FAIL;
			}
			return ActionResult.PASS;
		});
		/* End arm removed section */

		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, environment) -> {
			ContractsCommands.register(dispatcher);
		});

		ContractsLoot.register();
	}
}
