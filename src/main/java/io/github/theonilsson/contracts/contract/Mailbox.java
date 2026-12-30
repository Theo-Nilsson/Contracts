package io.github.theonilsson.contracts.contract;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.RegistryKey;
import net.minecraft.world.World;

public record Mailbox(BlockPos pos, String name, RegistryKey<World> world) {
}
