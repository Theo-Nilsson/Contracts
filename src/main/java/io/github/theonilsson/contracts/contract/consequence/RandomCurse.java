package io.github.theonilsson.contracts.contract.consequence;

import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.component.entity.ContractsPlayerComponent;
import io.github.theonilsson.contracts.contract.ContractConsequence;
import io.github.theonilsson.contracts.contract.ContractCurse;
import io.github.theonilsson.contracts.contract.CurseInstance;
import io.github.theonilsson.contracts.init.ContractsRegistries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class RandomCurse implements ContractConsequence {

	@Override
	public void apply(ServerPlayerEntity signer) {
		Set<Identifier> ids = ContractsRegistries.CURSES.getIds();
		if (ids.isEmpty()) {
			return;
		}

		Identifier id = ids.stream()
				.skip(ThreadLocalRandom.current().nextInt(ids.size()))
				.findFirst()
				.orElseThrow();

		ContractCurse curse = ContractsRegistries.CURSES.get(id);
		CurseInstance inst = new CurseInstance(curse);
		ContractsPlayerComponent.KEY.get(signer).addCurse(inst);
		signer.sendMessage(Text.translatable("consequence.contracts.random_curse.msg", inst.getCurse().getName().getString()), false);
	}

	@Override
	public Text getDescription() {
		return Text.translatable("consequence.contracts.random_curse");
	}

	@Override
	public Identifier getTexture() {
		return Contracts.id("textures/consequence/question.png");
	}
}
