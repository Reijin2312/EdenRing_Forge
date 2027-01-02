package paulevs.edenring.interfaces;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.level.block.Block;

public interface PottedPlant {
    boolean canPlantOn(Block block);

    default boolean canBePotted() {
        return true;
    }
    @OnlyIn(Dist.CLIENT)
	default String getPottedState() {
        return "";
    }
}

