package paulevs.edenring.world.features.plants;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.betterx.bclib.util.MHelper;
import paulevs.edenring.blocks.LimphiumSapling;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.world.features.basic.ScatterFeature;

public class LimphiumFeature extends ScatterFeature {
	public LimphiumFeature() {
		super(EdenBlocks.LIMPHIUM_SAPLING);
	}
	
	@Override
	public boolean place(WorldGenLevel featureLevel, net.minecraft.world.level.chunk.ChunkGenerator generator, net.minecraft.util.RandomSource featureRandom, net.minecraft.core.BlockPos featurePos) {
		BlockPos origin = featurePos;
		WorldGenLevel level = featureLevel;
		origin = getPosOnSurface(level, origin);
		return super.place(level, generator, featureRandom, origin);
	}
	
	@Override
	protected int getCount(RandomSource random) {
		return MHelper.randRange(5, 10, random);
	}
	
	@Override
	protected void placeBlock(WorldGenLevel level, BlockPos pos, BlockState state) {
		LimphiumSapling.grow(level, level.getRandom(), pos, state);
	}
}
