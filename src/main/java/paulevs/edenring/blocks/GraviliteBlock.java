package paulevs.edenring.blocks;

import net.neoforged.api.distmarker.Dist;

import com.google.common.collect.Maps;
import net.minecraft.client.renderer.block.model.BlockModel;

import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.betterx.bclib.blocks.BaseRotatedPillarBlock;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.models.PatternsHelper;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;

import java.util.Map;
import java.util.Optional;

public class GraviliteBlock extends BaseRotatedPillarBlock implements RuntimeBlockModelProvider {
	public GraviliteBlock() {
		super(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).lightLevel(state -> 15));
	}
	
	@Override
	public Object getModelVariant(Identifier stateId, BlockState blockState, Map modelCache) {
		Identifier pillarUp = Identifier.fromNamespaceAndPath(stateId.getNamespace(), "block/" + stateId.getPath());

		if (!modelCache.containsKey(pillarUp)) {
			Map<String, String> textures = Maps.newHashMap();
			String modId = stateId.getNamespace();
			String name = stateId.getPath();
			textures.put("%side%", modId + ":block/" + name + "_side");
			textures.put("%end%", modId + ":block/" + name + "_top");
			Optional<String> pattern = PatternsHelper.createJson(EdenPatterns.BLOCK_PILLAR_NO_SHADE, textures);
			modelCache.put(pillarUp, ModelsHelper.fromPattern(pattern));
		}
		
		return ModelsHelper.createRotatedModel(pillarUp, blockState.getValue(AXIS));
	}
	
	@Override
	public BlockModel getItemModel(Identifier itemID) {
		Map<String, String> textures = Maps.newHashMap();
		String modId = itemID.getNamespace();
		String name = itemID.getPath();
		textures.put("%side%", modId + ":block/" + name + "_side");
		textures.put("%end%", modId + ":block/" + name + "_top");
		Optional<String> pattern = PatternsHelper.createJson(EdenPatterns.BLOCK_PILLAR_NO_SHADE, textures);
		return ModelsHelper.fromPattern(pattern);
	}
}
