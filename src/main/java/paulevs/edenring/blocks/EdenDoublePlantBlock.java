package paulevs.edenring.blocks;

import net.neoforged.api.distmarker.Dist;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;


import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.betterx.bclib.blocks.BaseDoublePlantBlock;
import org.betterx.bclib.client.models.BasePatterns;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.models.ModelsHelper.MultiPartBuilder;
import org.betterx.bclib.client.models.PatternsHelper;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;
import org.betterx.bclib.items.tool.BaseShearsItem;
import org.jetbrains.annotations.Nullable;
import paulevs.edenring.EdenRing;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EdenDoublePlantBlock extends BaseDoublePlantBlock implements RuntimeBlockModelProvider {
	public @Nullable UnbakedModel getBlockModel(Identifier blockId, BlockState blockState) {
		String modId = blockId.getNamespace();
		String name = blockId.getPath() + (blockState.getValue(TOP) ? "_top" : "_bottom");
		Map<String, String> textures = Maps.newHashMap();
		textures.put("%texture%", name);
		textures.put("%modid%", modId);
		Optional<String> pattern = PatternsHelper.createJson(BasePatterns.BLOCK_CROSS, textures);
		return ModelsHelper.fromPattern(pattern);
	}

	@Override
	public Object getModelVariant(Identifier stateId, BlockState blockState, Map modelCache) {
		String modId = stateId.getNamespace();
		String name = stateId.getPath();
		MultiPartBuilder model = MultiPartBuilder.create(stateDefinition);
		for (boolean top : new boolean[]{false, true}) {
			Identifier modelId = RuntimeBlockModelProvider.remapModelIdentifier(stateId, blockState, top ? "_top" : "_bottom");
			Map<String, String> textures = Maps.newHashMap();
			textures.put("%texture%", name + (top ? "_top" : "_bottom"));
			textures.put("%modid%", modId);
			modelCache.put(modelId, ModelsHelper.fromPattern(PatternsHelper.createJson(BasePatterns.BLOCK_CROSS, textures)));
			model.part(modelId).setCondition(state -> state.getValue(TOP) == top).add();
		}
		return model.build();
	}
	public UnbakedModel getItemModel(Identifier itemID) {
		return  ModelsHelper.createBlockItem(EdenRing.makeID(itemID.getPath() + "_top"));
	}
	
	@Override
	protected boolean isTerrain(BlockState blockState) {
		Block block = blockState.getBlock();
		return block instanceof GrassBlock || block instanceof MossyStoneBlock || blockState.is(BlockTags.DIRT) || blockState.is(Blocks.FARMLAND);
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		var tool = builder.getParameter(LootContextParams.TOOL);
		if (tool != null && ((tool.canPerformAction(net.neoforged.neoforge.common.ItemAbilities.SHEARS_DIG) || tool.is(net.neoforged.neoforge.common.Tags.Items.TOOLS_SHEAR)) || tool.getTagEnchantments().keySet().stream().anyMatch(key -> key.is(Enchantments.SILK_TOUCH)))) {
			return Lists.newArrayList(new ItemStack(this));
		}
		else {
			return Collections.EMPTY_LIST;
		}
	}
}
