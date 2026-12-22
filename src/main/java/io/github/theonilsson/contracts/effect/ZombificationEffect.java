package io.github.theonilsson.contracts.effect;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.util.OriginsHelper;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectType;
import org.quiltmc.loader.api.QuiltLoader;

public class ZombificationEffect extends StatusEffect {

	public ZombificationEffect(StatusEffectType type, int color) {
		super(type, color);
	}

	@Override
	public void onApplied(LivingEntity entity, AttributeContainer attributes, int amplifier) {
		if (QuiltLoader.isModLoaded("origins")) {
			OriginsHelper.setSecondaryOrigin(entity, Contracts.id("zombie"));
		}
		super.onApplied(entity, attributes, amplifier);
	}
}
