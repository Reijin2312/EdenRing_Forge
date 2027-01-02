package paulevs.edenring.blocks;

import net.neoforged.api.distmarker.Dist;

import com.google.common.collect.Maps;
import net.minecraft.client.renderer.block.model.BlockModel;

import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.betterx.bclib.blocks.BaseBlockNotFull;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.models.PatternsHelper;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;

import java.util.Map;
import java.util.Optional;

public class MycoticLanternBlock extends BaseBlockNotFull implements RuntimeBlockModelProvider {
	private static final VoxelShape SHAPE = Shapes.or(box(2, 2, 2, 14, 14, 14), box(5, 0, 5, 11, 16, 11));
	
	public MycoticLanternBlock() {
		super(BlockBehaviour.Properties.ofFullCopy(Blocks.MUSHROOM_STEM).lightLevel(state -> 15));
	}
	
	@Override
	public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
		return SHAPE;
	}
	
	@Override
	public Object getModelVariant(Identifier stateId, BlockState blockState, Map modelCache) {
		Map<String, String> textures = Maps.newHashMap();
		String texture = stateId.getNamespace() + ":block/" + stateId.getPath();
		textures.put("%side%", texture + "_side");
		textures.put("%top%", texture + "_top");
		Optional<String> pattern = PatternsHelper.createJson(EdenPatterns.BLOCK_MYCOTIC_LANTERN, textures);
		return ModelsHelper.fromPattern(pattern);
	}
	
	@Override
	public BlockModel getItemModel(Identifier itemID) {
		Map<String, String> textures = Maps.newHashMap();
		String texture = itemID.getNamespace() + ":block/" + itemID.getPath();
		textures.put("%side%", texture + "_side");
		textures.put("%top%", texture + "_top");
		Optional<String> pattern = PatternsHelper.createJson(EdenPatterns.BLOCK_MYCOTIC_LANTERN, textures);
		return ModelsHelper.fromPattern(pattern);
	}
}
