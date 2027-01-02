package paulevs.edenring.blocks;

import net.minecraft.world.level.block.state.BlockBehaviour;
import org.betterx.bclib.blocks.BaseLeavesBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenParticles;

public class AuritisLeavesBlock extends BaseLeavesBlock {
	
	private static final com.mojang.serialization.MapCodec<AuritisLeavesBlock> CODEC = simpleCodec(AuritisLeavesBlock::new);

    @Override
    public com.mojang.serialization.MapCodec<AuritisLeavesBlock> codec() {
        return CODEC;
    }

    public AuritisLeavesBlock() {
        this(BlockBehaviour.Properties.ofFullCopy(Blocks.AZALEA_LEAVES).mapColor(MapColor.GOLD));
    }

    private AuritisLeavesBlock(BlockBehaviour.Properties properties) {
        super(EdenBlocks.AURITIS_SAPLING, properties);
	}

	@Override
	public void animateTick(BlockState blockState, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(128) == 0 && level.getBlockState(pos.below()).isAir()) {
			spawnFallingLeavesParticle(level, pos, random);
		}
	}

	@Override
	protected void spawnFallingLeavesParticle(Level level, BlockPos pos, RandomSource random) {
			float dx = random.nextFloat();
			float dz = random.nextFloat();
			level.addParticle(EdenParticles.AURITIS_LEAF_PARTICLE, pos.getX() + dx, pos.getY() - 0.01F, pos.getZ() + dz, 0, 0, 0);
	}
}
