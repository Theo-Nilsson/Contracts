package io.github.theonilsson.contracts.component.world;

import dev.onyxstudios.cca.api.v3.component.Component;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import io.github.theonilsson.contracts.Contracts;
import net.minecraft.util.math.BlockPos;

import java.util.Map;

public interface AetherWardComponent extends Component {

	ComponentKey<AetherWardComponent> KEY = ComponentRegistry.getOrCreate(Contracts.id("aether_ward"), AetherWardComponent.class);

	boolean isWardAt(BlockPos pos);
	void setWardAt(BlockPos pos);
	void removeWard(BlockPos pos);
	Map<BlockPos, Boolean> getWards();
}
