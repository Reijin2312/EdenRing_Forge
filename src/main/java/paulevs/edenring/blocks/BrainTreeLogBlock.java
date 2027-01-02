package paulevs.edenring.blocks;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.betterx.bclib.blocks.BaseRotatedPillarBlock;

public class BrainTreeLogBlock extends BaseRotatedPillarBlock {
	public BrainTreeLogBlock() {
		super(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).sound(BlockSoundSets.NETHERITE_BLOCK));
	}
}
