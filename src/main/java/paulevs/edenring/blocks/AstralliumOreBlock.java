package paulevs.edenring.blocks;

import com.google.common.collect.Maps;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;


import org.betterx.bclib.client.models.ModelsHelper;
import paulevs.edenring.EdenRing;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenItems;

import java.util.Collections;
import java.util.List;
import java.util.Map;


public class AstralliumOreBlock extends Block {
    public static BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.of().instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().sound(BlockSoundSets.STONE).strength(30f, 10f).lightLevel(s -> 2).requiresCorrectToolForDrops()
            .pushReaction(PushReaction.IMMOVEABLE);

    public AstralliumOreBlock() {
        super(PROPERTIES);
    }

    @Override
    public int getLightDampening(BlockState state) {
        return 15;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState blockstate, BlockGetter blockAccess, BlockPos pos, Direction side) {
        return 3;
    }

}
