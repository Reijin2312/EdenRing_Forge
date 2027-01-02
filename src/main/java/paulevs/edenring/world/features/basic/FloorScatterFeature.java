package paulevs.edenring.world.features.basic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import org.betterx.bclib.api.v2.levelgen.features.features.DefaultFeature;
import org.betterx.bclib.util.BlocksHelper;
import org.betterx.bclib.util.MHelper;

public class FloorScatterFeature extends DefaultFeature {
    private final com.mojang.serialization.MapCodec<net.minecraft.world.level.levelgen.feature.Feature> codec = com.mojang.serialization.MapCodec.unit(this);
    @Override public com.mojang.serialization.MapCodec<net.minecraft.world.level.levelgen.feature.Feature> codec() { return codec; }

	private Block block;
	private Block[] floors;
	private boolean checkAir;
	
	public FloorScatterFeature(Block block, Block... floors) {
		this(block, false, floors);
	}
	
	public FloorScatterFeature(Block block, boolean checkAir, Block... floors) {
		this.block = block;
		this.floors = floors;
		this.checkAir = checkAir;
	}
	
	@Override
	public boolean place(WorldGenLevel featureLevel, net.minecraft.world.level.chunk.ChunkGenerator generator, net.minecraft.util.RandomSource featureRandom, net.minecraft.core.BlockPos featurePos) {
		RandomSource random = featureRandom;
		BlockPos center = featurePos;
		WorldGenLevel level = featureLevel;
		
		MutableBlockPos pos = new MutableBlockPos();
		int count = MHelper.randRange(100, 200, random);
		for (int i = 0; i < count; i++) {
			int px = center.getX() + Mth.floor(Math.clamp(random.nextGaussian() * 2, -8, 8));
			int py = center.getY() + Mth.floor(Math.clamp(random.nextGaussian() * 2, -8, 8));
			int pz = center.getZ() + Mth.floor(Math.clamp(random.nextGaussian() * 2, -8, 8));
			pos.set(px, py, pz);
			for (Block floor: floors) {
				if (level.getBlockState(pos).is(floor) && (!checkAir || level.getBlockState(pos.above()).isAir())) {
					BlocksHelper.setWithoutUpdate(level, pos, block);
					break;
				}
			}
		}
		
		return true;
	}
}
