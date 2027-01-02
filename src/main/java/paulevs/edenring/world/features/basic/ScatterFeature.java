package paulevs.edenring.world.features.basic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.betterx.bclib.api.v2.levelgen.features.features.DefaultFeature;
import org.betterx.bclib.util.BlocksHelper;
import org.betterx.bclib.util.MHelper;

public class ScatterFeature extends DefaultFeature {
    private final com.mojang.serialization.MapCodec<net.minecraft.world.level.levelgen.feature.Feature> codec = com.mojang.serialization.MapCodec.unit(this);
    @Override public com.mojang.serialization.MapCodec<net.minecraft.world.level.levelgen.feature.Feature> codec() { return codec; }

	private Block block;
	private int count;
	
	public ScatterFeature(Block block) {
		this(block, -1);
	}

	public ScatterFeature(Block block, int count) {
		this.block = block;
		this.count = count;
	}
	
	@Override
	@SuppressWarnings("deprecation")
	public boolean place(WorldGenLevel featureLevel, net.minecraft.world.level.chunk.ChunkGenerator generator, net.minecraft.util.RandomSource featureRandom, net.minecraft.core.BlockPos featurePos) {
		RandomSource random = featureRandom;
		BlockPos center = featurePos;
		WorldGenLevel level = featureLevel;
		
		BlockState state = block.defaultBlockState();
		MutableBlockPos pos = new MutableBlockPos();
		int count = getCount(random);
		for (int i = 0; i < count; i++) {
			int px = center.getX() + Mth.floor(Math.clamp(random.nextGaussian() * 2 + 0.5F, -8, 8));
			int pz = center.getZ() + Mth.floor(Math.clamp(random.nextGaussian() * 2 + 0.5F, -8, 8));
			pos.setX(px);
			pos.setZ(pz);
			for (int y = 5; y > -5; y--) {
				pos.setY(center.getY() + y);
				if (level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP)) {
					pos.setY(pos.getY() + 1);
					if (level.getBlockState(pos).isAir() && state.canSurvive(level, pos)) {
						placeBlock(level, pos, state);
						break;
					}
				}
			}
		}
		
		return true;
	}
	
	protected int getCount(RandomSource random) {
		if (count > 0) {
			return MHelper.randRange(Math.max(1, count >> 1), count, random);
		}
		return MHelper.randRange(10, 20, random);
	}
	protected void placeBlock(WorldGenLevel level, BlockPos pos, BlockState state) {
		BlocksHelper.setWithoutUpdate(level, pos, state);
	}
}
