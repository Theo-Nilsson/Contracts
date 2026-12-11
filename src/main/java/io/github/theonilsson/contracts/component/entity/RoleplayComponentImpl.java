package io.github.theonilsson.contracts.component.entity;

import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;

public class RoleplayComponentImpl implements RoleplayComponent, AutoSyncedComponent {

	private int lives = 3;
	private Text nickname = Text.literal("");

	@Override public int lives() { return lives; }
	@Override public Text nickname() { return nickname; }
	@Override public boolean hasNickname() { return !nickname.getString().isBlank(); }
	@Override public Text getFullName() { return nickname.copy().append(" (" + lives() + "/3)"); }
	@Override public void setLives(int lives) { this.lives = lives;	}
	@Override public void setNickname(Text nickname) { this.nickname = nickname; }

	@Override
	public void readFromNbt(@NotNull NbtCompound tag) {
		lives = tag.getInt("lives");
		nickname = Text.Serializer.fromJson(tag.getString("nickname"));
	}

	@Override
	public void writeToNbt(@NotNull NbtCompound tag) {
		tag.putInt("lives", lives);
		tag.putString("nickname", Text.Serializer.toJson(nickname));
	}
}
