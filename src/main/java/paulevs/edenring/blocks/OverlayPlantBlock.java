package paulevs.edenring.blocks;

import net.neoforged.api.distmarker.Dist;

import com.google.common.collect.Maps;
import org.betterx.bclib.interfaces.BlockColorProvider;
import org.betterx.bclib.interfaces.ItemColorProvider;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.state.BlockState;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.models.PatternsHelper;
import org.betterx.bclib.interfaces.CustomColorProvider;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;
import org.betterx.ui.ColorUtil;

import java.util.Map;
import java.util.Optional;

public class OverlayPlantBlock extends SimplePlantBlock implements CustomColorProvider, RuntimeBlockModelProvider {
	public OverlayPlantBlock(boolean replaceable) {
		super(replaceable);
	}
	
	public OverlayPlantBlock(Properties settings) {
		super(settings);
	}
	
	@Override
	public UnbakedModel getBlockModel(Identifier blockId, BlockState blockState) {
		String modId = blockId.getNamespace();
		String name = blockId.getPath();
		Map<String, String> textures = Maps.newHashMap();
		textures.put("%texture%", modId + ":block/" + name + "_color");
		textures.put("%overlay%", modId + ":block/" + name + "_overlay");
		Optional<String> pattern = PatternsHelper.createJson(EdenPatterns.BLOCK_TINTED_CROSS_OVERLAY, textures);
		return ModelsHelper.fromPattern(pattern);
	}
	
	@Override
	public UnbakedModel getItemModel(Identifier itemID) {
		String modId = itemID.getNamespace();
		String name = itemID.getPath();
		Map<String, String> textures = Maps.newHashMap();
		textures.put("%texture%", modId + ":block/" + name + "_color");
		textures.put("%overlay%", modId + ":block/" + name + "_overlay");
		Optional<String> pattern = PatternsHelper.createJson(EdenPatterns.ITEM_TINTED_OVERLAY, textures);
		return ModelsHelper.fromPattern(pattern);
	}
	
	@Override
	public BlockColorProvider getProvider() {
		return (blockState, blockAndTintGetter, blockPos, i) -> {
			return blockAndTintGetter != null && blockPos != null ? BiomeColors.getAverageGrassColor(blockAndTintGetter, blockPos) : GrassColor.get(0.5D, 1.0D);
		};
	}
	
	@Override
	public ItemColorProvider getItemProvider() {
		return (itemStack, i) -> i == 1 ? GrassColor.get(0.5D, 1.0D) : ColorUtil.color(255, 255, 255);
	}
}
