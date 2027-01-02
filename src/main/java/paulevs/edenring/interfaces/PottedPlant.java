package paulevs.edenring.interfaces;

import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.level.block.Block;

public interface PottedPlant {
    boolean canPlantOn(Block block);

    default boolean canBePotted() {
        return true;
    }
	default String getPottedState() {
        return "";
    }
}

