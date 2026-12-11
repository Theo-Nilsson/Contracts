package io.github.theonilsson.contracts.component.world;

import dev.onyxstudios.cca.api.v3.component.Component;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.Mailbox;
import net.minecraft.util.math.BlockPos;

import java.util.Map;

public interface MailboxesComponent extends Component {

	ComponentKey<MailboxesComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("mailboxes"), MailboxesComponent.class);

	Mailbox getMailboxAt(BlockPos pos);
	Mailbox getMailbox(String name);
	void addMailbox(BlockPos pos, Mailbox mailbox);
	void removeMailbox(BlockPos pos);
	Map<BlockPos, Mailbox> getMailboxes();
}
