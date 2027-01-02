package paulevs.edenring.blocks;

import com.google.common.collect.Maps;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;

import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.models.PatternsHelper;

import java.util.Map;
import java.util.Optional;

public class AlaespesSmallBlock extends OverlayPlantBlock {
	public AlaespesSmallBlock() {
		super(true);
	}

	@Override
	public UnbakedModel getBlockModel(Identifier blockId, BlockState blockState) {
		String modId = blockId.getNamespace();
		Map<String, String> textures = Maps.newHashMap();
		textures.put("%texture%", modId + ":block/alaespes_color");
		textures.put("%overlay%", modId + ":block/alaespes_overlay");
		Optional<String> pattern = PatternsHelper.createJson(EdenPatterns.BLOCK_TINTED_CROSS_OVERLAY, textures);
		return ModelsHelper.fromPattern(pattern);
	}

	@Override
	public UnbakedModel getItemModel(Identifier itemID) {
		String modId = itemID.getNamespace();
		Map<String, String> textures = Maps.newHashMap();
		textures.put("%texture%", modId + ":block/alaespes_color");
		textures.put("%overlay%", modId + ":block/alaespes_overlay");
		Optional<String> pattern = PatternsHelper.createJson(EdenPatterns.ITEM_TINTED_OVERLAY, textures);
		return ModelsHelper.fromPattern(pattern);
	}
}
