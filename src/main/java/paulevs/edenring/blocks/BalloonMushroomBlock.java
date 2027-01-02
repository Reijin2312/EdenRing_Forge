package paulevs.edenring.blocks;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;

import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.wover.block.api.CustomBlockItemProvider;
import paulevs.edenring.BaseCTBlock;
import paulevs.edenring.items.BalloonMushroomBlockItem;


public class BalloonMushroomBlock extends BaseCTBlock implements CustomBlockItemProvider {
	public static final BooleanProperty NATURAL = EdenBlockProperties.NATURAL;
	
	public BalloonMushroomBlock() {
		super(BlockBehaviour.Properties.ofFullCopy(Blocks.MUSHROOM_STEM).mapColor(MapColor.COLOR_PURPLE));
		registerDefaultState(defaultBlockState().setValue(NATURAL, false));
	}
	
	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> stateManager) {
		super.createBlockStateDefinition(stateManager);
		stateManager.add(NATURAL);
	}
	
	@Override
	public BlockItem getCustomBlockItem(Identifier resourceLocation, Item.Properties itemProperties) {
		return new BalloonMushroomBlockItem(this, itemProperties);
	}
	

}
