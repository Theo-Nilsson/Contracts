package io.github.theonilsson.contracts.component.world;

import dev.onyxstudios.cca.api.v3.component.Component;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import io.github.theonilsson.contracts.Contracts;
import io.github.theonilsson.contracts.contract.AetherWard;
import net.minecraft.util.math.BlockPos;

import java.util.Map;

public interface AetherWardComponent extends Component {

	ComponentKey<AetherWardComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("aether_ward"), AetherWardComponent.class);

	AetherWard getAetheredBlock(BlockPos pos);
	void setAetheredBlock(AetherWard block);
	void removeAetheredBlock(BlockPos pos);
	Map<BlockPos, AetherWard> getWards();
}
