package io.github.theonilsson.contracts.init;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.effect.CaptivityEffect;
import io.github.theonilsson.contracts.effect.SeveranceEffect;
import io.github.theonilsson.contracts.effect.ZombificationEffect;
import io.github.theonilsson.contracts.registry.Register;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectType;
import net.minecraft.util.registry.Registry;

public class ContractsEffects implements Register<StatusEffect> {

	public static final ContractsEffects INSTANCE = new ContractsEffects();

	public static final StatusEffect SEVERANCE = INSTANCE.register("severance", new SeveranceEffect(StatusEffectType.HARMFUL, 3035801));
	public static final StatusEffect CAPTIVITY = INSTANCE.register("captivity", new CaptivityEffect(StatusEffectType.NEUTRAL, 12764113));
	public static final StatusEffect ZOMBIFICATION = INSTANCE.register("zombification", new ZombificationEffect(StatusEffectType.HARMFUL, 5149489));

	private ContractsEffects() {}

	@Override
	public Registry<StatusEffect> registry() {
		return Registry.STATUS_EFFECT;
	}

	public void init() {
		Contracts.LOGGER.info("Registering effects for {}", Contracts.MOD_ID);
	}
}
