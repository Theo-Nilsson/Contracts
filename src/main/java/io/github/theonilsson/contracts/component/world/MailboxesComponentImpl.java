package io.github.theonilsson.contracts.component.world;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import io.github.theonilsson.contracts.contract.Mailbox;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class MailboxesComponentImpl implements MailboxesComponent, AutoSyncedComponent {

	private static final Map<BlockPos, Mailbox> mailboxes = new HashMap<>();

	@Override @Nullable public Mailbox getMailboxAt(BlockPos pos) { return mailboxes.get(pos); }
	@Override
	@Nullable
	public Mailbox getMailbox(String name) {
		for (Mailbox mailbox : mailboxes.values()) {
			if (mailbox.name().equals(name)) {
				return mailbox;
			}
		}
		return null;
	}
	@Override public void addMailbox(BlockPos pos, Mailbox mailbox) { mailboxes.put(pos, mailbox); }
	@Override public void removeMailbox(BlockPos pos) { mailboxes.remove(pos); }
	@Override public Map<BlockPos, Mailbox> getMailboxes() { return mailboxes; }

	@Override
	public void readFromNbt(@NotNull NbtCompound tag) {
		mailboxes.clear();
		NbtList blockList = tag.getList("mailboxes", NbtCompound.COMPOUND_TYPE);
		for (int i = 0; i < blockList.size(); i++) {
			NbtCompound blockTag = blockList.getCompound(i);
			BlockPos pos = BlockPos.fromLong(blockTag.getLong("pos"));
			String name = blockTag.getString("name");
			Identifier id = new Identifier(blockTag.getString("dimension"));
			mailboxes.put(pos, new Mailbox(pos, name, RegistryKey.of(Registry.WORLD_KEY, id)));
		}
	}

	@Override
	public void writeToNbt(@NotNull NbtCompound tag) {
		NbtList list = new NbtList();
		for (Mailbox mailbox : mailboxes.values()) {
			NbtCompound mailboxTag = new NbtCompound();
			mailboxTag.putLong("pos", mailbox.pos().asLong());
			mailboxTag.putString("name", mailbox.name());
			mailboxTag.putString("dimension", mailbox.world().getValue().toString());
			list.add(mailboxTag);
		}
		tag.put("mailboxes", list);
	}
}
