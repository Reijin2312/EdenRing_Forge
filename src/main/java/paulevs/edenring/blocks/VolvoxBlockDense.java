package paulevs.edenring.blocks;

import net.neoforged.api.distmarker.Dist;

import net.minecraft.client.resources.model.UnbakedModel;

import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import org.betterx.bclib.behaviours.BehaviourBuilders;
import org.betterx.bclib.blocks.BaseBlock;
import org.betterx.bclib.client.models.ModelsHelper;
import org.betterx.bclib.client.models.PatternsHelper;
import org.betterx.bclib.interfaces.RuntimeBlockModelProvider;

import java.util.Optional;

public class VolvoxBlockDense extends BaseBlock implements RuntimeBlockModelProvider {
	public VolvoxBlockDense() {
		super(BehaviourBuilders.createWood().strength(1F).sound(BlockSoundSets.SLIME_BLOCK));
	}
	
	@Override
	public UnbakedModel getItemModel(Identifier itemID) {
		Optional<String> pattern = PatternsHelper.createBlockSimple(itemID);
		return ModelsHelper.fromPattern(pattern);
	}
	

}
