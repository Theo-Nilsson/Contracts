package io.github.theonilsson.contracts.component.entity;

import dev.onyxstudios.cca.api.v3.component.Component;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import io.github.theonilsson.contracts.Contracts;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;

public interface DebuffComponent extends Component {

	ComponentKey<DebuffComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("debuff"), DebuffComponent.class);

	boolean isArmRemoved(Arm arm);
	boolean isArmRemoved(Hand hand);
	void setArmRemoved(Arm arm);
	void setArmRemoved(Arm arm, boolean removed);
	int maxHpLost();
	void addMaxHpLost(int loss);
	void resetMaxHpLost();
	void applyHpLoss();
}
