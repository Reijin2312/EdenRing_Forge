package paulevs.edenring.blocks;

import net.neoforged.api.distmarker.Dist;

import com.google.common.collect.Maps;
import net.minecraft.client.renderer.block.model.BlockModel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.betterx.bclib.blocks.BaseAttachedBlock;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.render.BCLRenderLayer;
import org.betterx.bclib.interfaces.RenderLayerProvider;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;

import java.util.EnumMap;

public class GraviliteShardsBlock extends BaseAttachedBlock implements RenderLayerProvider, RuntimeBlockModelProvider {
	private static final EnumMap<Direction, VoxelShape> BOUNDING_SHAPES = Maps.newEnumMap(Direction.class);
	
	public GraviliteShardsBlock() {
		super(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_CLUSTER).lightLevel(state -> 15).noCollision().noOcclusion());
	}
	
	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		return BOUNDING_SHAPES.get(state.getValue(FACING));
	}
	
	@Override
	public BCLRenderLayer getRenderLayer() {
		return BCLRenderLayer.CUTOUT;
	}
	

	
	@Override
	public BlockModel getItemModel(Identifier itemID) {
		return ModelsHelper.createBlockItem(itemID);
	}
	
	static {
		BOUNDING_SHAPES.put(Direction.UP, box(2, 0, 2, 14, 15, 14));
		BOUNDING_SHAPES.put(Direction.DOWN, box(2, 1, 2, 14, 16, 14));
		BOUNDING_SHAPES.put(Direction.NORTH, box(2, 2, 1, 14, 14, 16));
		BOUNDING_SHAPES.put(Direction.SOUTH, box(2, 2, 0, 14, 14, 15));
		BOUNDING_SHAPES.put(Direction.WEST, box(1, 2, 2, 16, 14, 14));
		BOUNDING_SHAPES.put(Direction.EAST, box(0, 2, 2, 15, 14, 14));
	}
}
