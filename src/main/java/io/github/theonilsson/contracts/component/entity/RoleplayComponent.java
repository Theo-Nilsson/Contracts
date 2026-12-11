package io.github.theonilsson.contracts.component.entity;

import dev.onyxstudios.cca.api.v3.component.Component;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import io.github.theonilsson.contracts.Contracts;
import net.minecraft.text.Text;

public interface RoleplayComponent extends Component {

	ComponentKey<RoleplayComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("roleplay"), RoleplayComponent.class);

	int lives();
	Text nickname();
	boolean hasNickname();
	Text getFullName();
	void setLives(int lives);
	void setNickname(Text nickname);
}
