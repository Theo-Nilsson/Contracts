package io.github.theonilsson.contracts.init;

import dev.onyxstudios.cca.api.v3.entity.EntityComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentInitializer;
import dev.onyxstudios.cca.api.v3.entity.RespawnCopyStrategy;
import dev.onyxstudios.cca.api.v3.item.ItemComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.item.ItemComponentInitializer;
import dev.onyxstudios.cca.api.v3.world.WorldComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.world.WorldComponentInitializer;
import io.github.theonilsson.contracts.component.entity.DebuffComponent;
import io.github.theonilsson.contracts.component.entity.DebuffComponentImpl;
import io.github.theonilsson.contracts.component.entity.SoulboundComponent;
import io.github.theonilsson.contracts.component.entity.SoulboundComponentImpl;
import io.github.theonilsson.contracts.component.item.ContractComponent;
import io.github.theonilsson.contracts.component.item.ContractComponentImpl;
import io.github.theonilsson.contracts.component.world.AetherWardComponent;
import io.github.theonilsson.contracts.component.world.AetherWardComponentImpl;
import io.github.theonilsson.contracts.component.world.MailboxesComponent;
import io.github.theonilsson.contracts.component.world.MailboxesComponentImpl;

public class ContractsComponents implements ItemComponentInitializer, EntityComponentInitializer, WorldComponentInitializer {

	@Override
	public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
		registry.registerForPlayers(DebuffComponent.KEY, DebuffComponentImpl::new, RespawnCopyStrategy.CHARACTER);
		registry.registerForPlayers(SoulboundComponent.KEY, SoulboundComponentImpl::new, RespawnCopyStrategy.CHARACTER);
	}

	@Override
	public void registerItemComponentFactories(ItemComponentFactoryRegistry registry) {
		registry.register(ContractsItems.CONTRACT, ContractComponent.KEY, ContractComponentImpl::new);
	}

	@Override
	public void registerWorldComponentFactories(WorldComponentFactoryRegistry registry) {
		registry.register(AetherWardComponent.KEY, world -> new AetherWardComponentImpl());
		registry.register(MailboxesComponent.KEY, world -> new MailboxesComponentImpl());
	}
}
