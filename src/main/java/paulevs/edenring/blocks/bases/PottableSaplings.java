package paulevs.edenring.blocks.bases;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.betterx.bclib.behaviours.interfaces.BehaviourSapling;
import org.betterx.bclib.blocks.FeatureSaplingBlock;
import org.betterx.bclib.interfaces.SurvivesOn;
import paulevs.edenring.interfaces.PottedPlant;

public abstract class PottableSaplings extends FeatureSaplingBlock implements PottedPlant, BehaviourSapling, SurvivesOn {

    public PottableSaplings(FeatureSupplier featureSupplier) {
        super(featureSupplier);
    }

    public PottableSaplings(int light, FeatureSupplier featureSupplier) {
        super(light, featureSupplier);
    }


    @Override
    public boolean canPlantOn(Block block) {
        return isSurvivable(block.defaultBlockState());
    }

    @Override
    protected boolean mayPlaceOn(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos) {
        return isSurvivable(blockState);
    }
}
