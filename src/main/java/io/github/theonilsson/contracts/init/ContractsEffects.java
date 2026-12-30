package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.effect.SeveranceEffect;
import io.github.theonilsson.contracts.register.Register;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectType;
import net.minecraft.util.registry.Registry;

public class ContractsEffects implements Register<StatusEffect> {

	public static final ContractsEffects INSTANCE = new ContractsEffects();

	public static final StatusEffect SEVERANCE = INSTANCE.register(Contracts.id("severance"), new SeveranceEffect(StatusEffectType.HARMFUL, 3035801));

	private ContractsEffects() {}

	@Override
	public Registry<StatusEffect> registry() {
		return Registry.STATUS_EFFECT;
	}
}
