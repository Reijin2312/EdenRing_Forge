package paulevs.edenring;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.betterx.bclib.blocks.BaseBlock;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.render.BCLRenderLayer;
import org.betterx.bclib.interfaces.RenderLayerProvider;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;
import org.betterx.bclib.util.BlocksHelper;

import paulevs.edenring.blocks.EdenBlockProperties;


public class BaseCTBlock extends BaseBlock implements RenderLayerProvider, RuntimeBlockModelProvider {
	public static final BooleanProperty[] DIRECTIONS = EdenBlockProperties.DIRECTIONS;
	
	public BaseCTBlock(Properties settings) {
		super(settings);
		BlockState state = getStateDefinition().any();
		for (BooleanProperty property: DIRECTIONS) {
			state = state.setValue(property, false);
		}
		registerDefaultState(state);
	}
	
	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> stateManager) {
		stateManager.add(DIRECTIONS);
	}
	
	@Override
	public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction facing, BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
		return getConnectedState(state, level, pos);
	}
	
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockPos pos = ctx.getClickedPos();
		Level level = ctx.getLevel();
		return getConnectedState(null, level, pos);
	}
	
	public BlockState getConnectedState(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {
		if (state == null) state = defaultBlockState();
		for (Direction dir: BlocksHelper.DIRECTIONS) {
			boolean value = canConnect(state, dir, level.getBlockState(pos.relative(dir)));
			state = state.setValue(DIRECTIONS[dir.get3DDataValue()], value);
		}
		return state;
	}
	
	protected boolean canConnect(BlockState center, Direction dir, BlockState side) {
		return side.is(this);
	}


	
	protected Axis getCrossAxis(Axis axis) {
		switch (axis) {
			case X -> { return Axis.Z; }
			case Z -> { return Axis.X; }
			case Y -> { return Axis.Z; }
		}
		return Axis.X;
	}
	
	@Override
	public BCLRenderLayer getRenderLayer() {
		return BCLRenderLayer.CUTOUT;
	}
}
