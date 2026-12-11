package io.github.theonilsson.contracts.init;

import dev.onyxstudios.cca.api.v3.entity.EntityComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentInitializer;
import dev.onyxstudios.cca.api.v3.entity.RespawnCopyStrategy;
import dev.onyxstudios.cca.api.v3.item.ItemComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.item.ItemComponentInitializer;
import dev.onyxstudios.cca.api.v3.world.WorldComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.world.WorldComponentInitializer;
import io.github.theonilsson.contracts.component.entity.*;
import io.github.theonilsson.contracts.component.item.ContractComponent;
import io.github.theonilsson.contracts.component.world.*;

import javax.management.relation.Role;

public class ContractsComponents implements EntityComponentInitializer, WorldComponentInitializer, ItemComponentInitializer {

	@Override
	public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
		registry.registerForPlayers(ContractsPlayerComponent.KEY, ContractsPlayerComponent::new, RespawnCopyStrategy.CHARACTER);
		registry.registerForPlayers(BoundStackComponent.KEY, p -> new BoundStackComponentImpl(), RespawnCopyStrategy.CHARACTER);
		registry.registerForPlayers(RoleplayComponent.KEY, p -> new RoleplayComponentImpl(), RespawnCopyStrategy.CHARACTER);
	}

	@Override
	public void registerWorldComponentFactories(WorldComponentFactoryRegistry registry) {
		registry.register(ContractWorldComponent.KEY, ContractWorldComponent::new);
		registry.register(AetherWardComponent.KEY, world -> new AetherWardComponentImpl());
		registry.register(MailboxesComponent.KEY, world -> new MailboxesComponentImpl());
	}

	@Override
	public void registerItemComponentFactories(ItemComponentFactoryRegistry registry) {
		registry.register(ContractsItems.CONTRACT, ContractComponent.KEY, ContractComponent::new);
	}
}
