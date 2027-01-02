package paulevs.edenring.blocks;

import net.neoforged.api.distmarker.Dist;

import com.google.common.collect.Maps;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import org.betterx.bclib.blocks.BaseVineBlock;
import org.betterx.wover.block.api.BlockProperties.TripleShape;
import org.betterx.bclib.client.models.BasePatterns;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.models.PatternsHelper;

import java.util.Map;
import java.util.Optional;

public class SimpleVineBlock extends BaseVineBlock {
	private final boolean tripple;
	
	public SimpleVineBlock() {
		this(false);
	}
	
	public SimpleVineBlock(boolean tripple) {
		this.tripple = tripple;
	}
	public Object getModelVariant(Identifier stateId, BlockState blockState, Map modelCache) {
		String modId = stateId.getNamespace();
		String name = stateId.getPath();
		if (tripple && blockState.getValue(BaseVineBlock.SHAPE) == TripleShape.TOP) {
			name += "_top";
		}
		if (blockState.getValue(BaseVineBlock.SHAPE) == TripleShape.BOTTOM) {
			name += "_bottom";
		}
		Map<String, String> textures = Maps.newHashMap();
		textures.put("%modid%", modId);
		textures.put("%texture%", name);
		Optional<String> pattern = PatternsHelper.createJson(BasePatterns.BLOCK_CROSS, textures);
		return ModelsHelper.fromPattern(pattern);
	}
	public BlockModel getItemModel(Identifier itemID) {
		String modId = itemID.getNamespace();
		String name = itemID.getPath();
		Map<String, String> textures = Maps.newHashMap();
		textures.put("%modid%", modId);
		textures.put("%texture%", name + "_bottom");
		Optional<String> pattern = PatternsHelper.createJson(BasePatterns.BLOCK_CROSS, textures);
		return ModelsHelper.fromPattern(pattern);
	}
}
