package paulevs.edenring.client.entities.renderers;

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.entities.models.LilWormEntityModel;
import paulevs.edenring.entities.LilWormEntity;
import paulevs.edenring.registries.EdenEntitiesRenderers;

public class LilWormEntityRenderer extends MobRenderer<LilWormEntity, LilWormEntityRenderer.State, LilWormEntityModel> {
	private static final Identifier TEXTURE = EdenRing.makeID("textures/entity/lil_worm.png");

	public LilWormEntityRenderer(Context context) {
		super(context, new LilWormEntityModel(context.bakeLayer(EdenEntitiesRenderers.LIL_WORM_MODEL)), 0.2F);
	}

	@Override
	public Identifier getTextureLocation(State state) {
		return TEXTURE;
	}

    public static final class State extends LivingEntityRenderState {
        public final net.minecraft.world.entity.AnimationState move = new net.minecraft.world.entity.AnimationState();
        public final net.minecraft.world.entity.AnimationState death = new net.minecraft.world.entity.AnimationState();
    }
    @Override public State createRenderState() { return new State(); }

    @Override public void extractRenderState(LilWormEntity mob, State state, float partialTick) {
        super.extractRenderState(mob, state, partialTick);
        state.move.copyFrom(mob.moveAnimationState);
        state.death.copyFrom(mob.deathAnimationState);
    }
}
