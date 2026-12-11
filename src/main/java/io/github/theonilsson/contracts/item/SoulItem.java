package io.github.theonilsson.contracts.item;

import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class SoulItem extends Item {

	public SoulItem(Settings settings) {
		super(settings);
	}

	public static void setEntity(ItemStack stack, EntityType<?> entity) {
		NbtCompound nbt = stack.getOrCreateNbt();
		nbt.putString("entity", Registry.ENTITY_TYPE.getId(entity).toString());
	}

	public static Optional<EntityType<?>> getEntity(ItemStack stack) {
		NbtCompound nbt = stack.getOrCreateNbt();
		Identifier id = new Identifier(nbt.getString("entity"));
		return Registry.ENTITY_TYPE.getOrEmpty(id);
	}

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		super.appendTooltip(stack, world, tooltip, context);
		Optional<EntityType<?>> opt = getEntity(stack);
		if (opt.isEmpty()) return;
		tooltip.add(Text.translatable(opt.get().getTranslationKey()).formatted(Formatting.GRAY));
	}
}
