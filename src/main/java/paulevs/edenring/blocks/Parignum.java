package paulevs.edenring.blocks;

import net.neoforged.api.distmarker.Dist;

import com.google.common.collect.Maps;
import net.minecraft.client.resources.model.UnbakedModel;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.models.PatternsHelper;

import java.util.Map;
import java.util.Optional;

public class Parignum extends SixSidePlant {
	public Parignum() {
		super(BlockBehaviour.Properties.ofFullCopy(Blocks.VINE));
	}



	@Override
	public UnbakedModel getItemModel(Identifier itemID) {
		String modId = itemID.getNamespace();
		String name = itemID.getPath();
		Map<String, String> textures = Maps.newHashMap();
		textures.put("%texture%", modId + ":block/" + name);
		textures.put("%overlay%", modId + ":block/" + name + "_flowers_1");
		Optional<String> pattern = PatternsHelper.createJson(EdenPatterns.ITEM_TINTED_OVERLAY, textures);
		return ModelsHelper.fromPattern(pattern);
	}
	private UnbakedModel makeModel(Identifier stateId, String overlay) {
		String path = stateId.getPath();
		if (path.startsWith("block/")) {
			path = path.substring("block/".length());
		}
		Map<String, String> textures = Maps.newHashMap();
		Identifier patternID;
		if (overlay == null) {
			textures.put("%texture%", stateId.getNamespace() + ":block/" + path);
			patternID = EdenPatterns.BLOCK_PLANE_TINT;
		}
		else {
			textures.put("%texture%", stateId.getNamespace() + ":block/" + path);
			textures.put("%overlay%", stateId.getNamespace() + ":block/" + path + overlay);
			patternID = EdenPatterns.BLOCK_PLANE_OVERLAY;
		}
		Optional<String> pattern = PatternsHelper.createJson(patternID, textures);
		return ModelsHelper.fromPattern(pattern);
	}
}
