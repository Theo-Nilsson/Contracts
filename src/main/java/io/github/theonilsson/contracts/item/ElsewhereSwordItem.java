package io.github.theonilsson.contracts.item;

import io.github.theonilsson.contracts.init.ContractsEffects;
import io.github.theonilsson.contracts.init.ContractsItems;
import io.github.theonilsson.contracts.parry.ParryManager;
import io.github.theonilsson.contracts.parry.ParryState;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ElsewhereSwordItem extends SwordItem {

	public ElsewhereSwordItem(ToolMaterial toolMaterial, Settings settings) {
		super(toolMaterial, 2, -2.4f, settings);
	}

	public static void teleportEntity(ItemStack stack, LivingEntity entity, boolean isAttacker) {
		World world = entity.world;
		if (!entity.world.isClient()) {
			if (entity instanceof PlayerEntity) {
				if (isAttacker) {
					if (((PlayerEntity) entity).getItemCooldownManager().isCoolingDown(ContractsItems.ELSEWHERE_SWORD)) return;
				}
			}
			if (entity.hasStatusEffect(ContractsEffects.SEVERANCE))
				if (entity.getStatusEffect(ContractsEffects.SEVERANCE).getAmplifier() >= 1) return;
			for(int i = 0; i < 16; ++i) {
				double g = entity.getX() + (entity.getRandom().nextDouble() - (double)0.5F) * (double)16.0F;
				double h = MathHelper.clamp(entity.getY() + (double)(entity.getRandom().nextInt(16) - 8), world.getBottomY(), world.getBottomY() + ((ServerWorld)world).m_aqoiocut() - 1);
				double j = entity.getZ() + (entity.getRandom().nextDouble() - (double)0.5F) * (double)16.0F;
				if (entity.hasVehicle()) {
					entity.stopRiding();
				}

				Vec3d vec3d = entity.getPos();
				if (entity.teleport(g, h, j, true)) {
					world.emitGameEvent(GameEvent.TELEPORT, vec3d, GameEvent.Context.create(entity));
					entity.playSound(SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT, 1.0F, 1.0F);
					entity.playSound(SoundEvents.ITEM_CHORUS_FRUIT_TELEPORT, 1.0F, 1.0F);
					break;
				}
			}

			if (entity instanceof PlayerEntity) {
				if (isAttacker) ((PlayerEntity) entity).getItemCooldownManager().set(ContractsItems.ELSEWHERE_SWORD, 10);
			}
		}
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		if (!(user instanceof ServerPlayerEntity player)) return super.use(world, user, hand);
		ParryState state = ParryManager.get(player);
		if (state.canParry()) {
			state.startParry();
		}
		return super.use(world, user, hand);
	}

	@Override
	public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
		world.getOtherEntities(entity, entity.getBoundingBox().expand(10.0D, 10.0D, 10.0D), target -> target instanceof LivingEntity).forEach(target -> {
			((LivingEntity) target).addStatusEffect(new StatusEffectInstance(ContractsEffects.SEVERANCE, 200, 0, false, false));
		});
		super.inventoryTick(stack, world, entity, slot, selected);
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		tooltip.add(Text.translatable("item.contracts.elsewhere_sword.ability", "Attack").formatted(Formatting.GRAY).append(Text.literal("Displacement").formatted(Formatting.DARK_PURPLE)));
		tooltip.add(Text.translatable("item.contracts.elsewhere_sword.ability", "Use").formatted(Formatting.GRAY).append(Text.literal("Parry").formatted(Formatting.BLUE)));
	}
}
