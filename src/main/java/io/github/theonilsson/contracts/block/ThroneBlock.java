package io.github.theonilsson.contracts.block;

import net.minecraft.block.Blocks;
import net.minecraft.block.StairsBlock;

public class ThroneBlock extends StairsBlock {

	public ThroneBlock(Settings settings) {
		super(Blocks.CUT_SANDSTONE.getDefaultState(), settings);
	}
}
