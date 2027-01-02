package paulevs.edenring.blocks;

import net.neoforged.api.distmarker.Dist;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;


import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.betterx.bclib.behaviours.BehaviourBuilders;
import org.betterx.bclib.blocks.BaseBlockNotFull;
import org.betterx.bclib.client.models.BasePatterns;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.models.ModelsHelper.MultiPartBuilder;
import org.betterx.bclib.client.models.PatternsHelper;
import org.betterx.bclib.client.render.BCLRenderLayer;
import org.betterx.bclib.interfaces.RenderLayerProvider;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;
import org.betterx.bclib.items.tool.BaseShearsItem;
import org.betterx.bclib.util.BlocksHelper;
import paulevs.edenring.blocks.EdenBlockProperties.QuadShape;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ShadedVineBlock extends BaseBlockNotFull implements RenderLayerProvider, BonemealableBlock, RuntimeBlockModelProvider {
	public static final EnumProperty<QuadShape> SHAPE = EdenBlockProperties.QUAD_SHAPE;
	private static final VoxelShape VOXEL_SHAPE = Block.box(2, 0, 2, 14, 16, 14);
	
	public ShadedVineBlock() {
		this(BehaviourBuilders.createPlant().sound(BlockSoundSets.VINE).noCollision().noOcclusion());
	}
	
	public ShadedVineBlock(Properties properties) {
		super(properties);
		registerDefaultState(getStateDefinition().any().setValue(SHAPE, QuadShape.SMALL));
	}
	
	@Override
	public Object getModelVariant(Identifier stateId, BlockState blockState, Map modelCache) {
		String modId = stateId.getNamespace();
		String name = stateId.getPath();
		MultiPartBuilder model = MultiPartBuilder.create(stateDefinition);
		for (QuadShape shape : QuadShape.values()) {
			String suffix = switch (shape) {
				case TOP -> "_top";
				case BOTTOM -> "_bottom";
				case SMALL -> "_small";
				case MIDDLE -> "";
			};
			Identifier modelId = RuntimeBlockModelProvider.remapModelIdentifier(
					stateId, blockState, suffix.isEmpty() ? "_mid" : suffix
			);
			Map<String, String> textures = Maps.newHashMap();
			textures.put("%modid%", modId);
			textures.put("%texture%", name + suffix);
			modelCache.put(modelId, ModelsHelper.fromPattern(PatternsHelper.createJson(BasePatterns.BLOCK_CROSS, textures)));
			model.part(modelId).setCondition(state -> state.getValue(SHAPE) == shape).add();
		}
		return model.build();
	}
	
	@Override
	public UnbakedModel getItemModel(Identifier itemID) {
		String modId = itemID.getNamespace();
		String name = itemID.getPath();
		Map<String, String> textures = Maps.newHashMap();
		textures.put("%modid%", modId);
		textures.put("%texture%", name + "_bottom");
		Optional<String> pattern = PatternsHelper.createJson(BasePatterns.ITEM_BLOCK, textures);
		return ModelsHelper.fromPattern(pattern);
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> stateManager) {
		stateManager.add(SHAPE);
	}
	
	@Override
	public VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ePos) {
		return VOXEL_SHAPE;
	}
	
	public boolean canGenerate(BlockState state, LevelReader world, BlockPos pos) {
		return isSupport(state, world, pos);
	}
	
	@Override
	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		return isSupport(state, world, pos);
	}
	
	protected boolean isSupport(BlockState state, LevelReader world, BlockPos pos) {
		BlockState up = world.getBlockState(pos.above());
		return up.is(this) || up.is(BlockTags.LEAVES) || canSupportCenter(world, pos.above(), Direction.DOWN);
	}
	
	@Override
	public BlockState updateShape(BlockState state, net.minecraft.world.level.LevelReader world, net.minecraft.world.level.ScheduledTickAccess ticks, BlockPos pos, Direction facing, BlockPos neighborPos, BlockState neighborState, net.minecraft.util.RandomSource random) {
		if (!canSurvive(state, world, pos)) {
			return Blocks.AIR.defaultBlockState();
		}
		else {
			if (!world.getBlockState(pos.below()).is(this)) {
				if (world.getBlockState(pos.above()).is(this)) return state.setValue(SHAPE, QuadShape.BOTTOM);
				return state.setValue(SHAPE, QuadShape.SMALL);
			}
			else if (!world.getBlockState(pos.above()).is(this)) return state.setValue(SHAPE, QuadShape.TOP);
			return state.setValue(SHAPE, QuadShape.MIDDLE);
		}
	}
	
	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		var tool = builder.getParameter(LootContextParams.TOOL);
		if (tool != null && ((tool.canPerformAction(net.neoforged.neoforge.common.ItemAbilities.SHEARS_DIG) || tool.is(net.neoforged.neoforge.common.Tags.Items.TOOLS_SHEAR)) || tool.getTagEnchantments().keySet().stream().anyMatch(enchantment -> enchantment.is(Enchantments.SILK_TOUCH)))) {
			return Lists.newArrayList(new ItemStack(this));
		}
		else {
			return Lists.newArrayList();
		}
	}
	
	@Override
	public BCLRenderLayer getRenderLayer() {
		return BCLRenderLayer.CUTOUT;
	}
	
	@Override
	public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state, net.minecraft.world.level.block.BonemealSource source) {
		while (world.getBlockState(pos).getBlock() == this) {
			pos = pos.below();
		}
		return world.getBlockState(pos).isAir();
	}
	
	@Override
	public boolean isBonemealSuccess(Level world, RandomSource random, BlockPos pos, BlockState state, net.minecraft.world.level.block.BonemealSource source) {
		while (world.getBlockState(pos).getBlock() == this) {
			pos = pos.below();
		}
		return world.isEmptyBlock(pos);
	}
	
	@Override
	public void performBonemeal(ServerLevel world, RandomSource random, BlockPos pos, BlockState state, net.minecraft.world.level.block.BonemealSource source) {
		while (world.getBlockState(pos).getBlock() == this) {
			pos = pos.below();
		}
		world.setBlockAndUpdate(pos, defaultBlockState());
		BlocksHelper.setWithoutUpdate(world, pos, defaultBlockState());
	}
}
