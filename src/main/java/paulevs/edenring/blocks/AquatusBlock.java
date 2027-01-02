package paulevs.edenring.blocks;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.betterx.bclib.blocks.BaseRotatedPillarBlock;

public class AquatusBlock extends BaseRotatedPillarBlock {
	public AquatusBlock() {
		super(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(BlockSoundSets.WART_BLOCK));
	}
}
