package io.github.theonilsson.contracts.contract.curse;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.ContractCurse;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class SalmonellaCurse implements ContractCurse {

	@Override
	public Identifier getId() {
		return Contracts.id("salmonella");
	}

	@Override
	public Text getName() {
		return Text.translatable("curse.contracts.salmonella");
	}

	@Override
	public Text getDescription() {
		return Text.translatable("curse.contracts.salmonella.desc");
	}

	@Override
	public void apply(ServerPlayerEntity player) {
		player.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 200, 1));
		player.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 200, 0));
	}

	@Override
	public void tick(ServerPlayerEntity player) {
	}
}
