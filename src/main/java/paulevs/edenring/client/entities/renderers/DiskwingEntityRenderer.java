package paulevs.edenring.client.entities.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;


import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import paulevs.edenring.client.entities.models.DiskwingEntityModel;
import paulevs.edenring.entities.DiskwingEntity;
import paulevs.edenring.entities.DiskwingEntity.DiskwingType;
import paulevs.edenring.registries.EdenEntitiesRenderers;
public class DiskwingEntityRenderer extends MobRenderer<DiskwingEntity, DiskwingEntityRenderer.State, DiskwingEntityModel> {
	public static final class State extends LivingEntityRenderState {
        public DiskwingType variant;
        public float verticalSpeed;
        public float size;
    }

    public DiskwingEntityRenderer(Context ctx) {
        super(ctx, new DiskwingEntityModel(ctx.bakeLayer(EdenEntitiesRenderers.DISKWING_MODEL)), 0.5F);
        addLayer(new net.minecraft.client.renderer.entity.layers.RenderLayer<State, DiskwingEntityModel>(this) {
            @Override
            public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, State state, float yaw, float pitch) {
                nodes.order(1).submitModel(getParentModel(), state, pose, RenderTypes.eyes(state.variant.getGlow()),
                        15728880, OverlayTexture.NO_OVERLAY, -1, null, state.outlineColor, null);
            }
        });
    }

    @Override public State createRenderState() { return new State(); }

    @Override public void extractRenderState(DiskwingEntity mob, State state, float partialTick) {
        super.extractRenderState(mob, state, partialTick);
        state.variant = mob.getVariant();
        state.size = mob.getDiskwingScale();
        state.verticalSpeed = (float) mob.getDeltaMovement().y;
    }

    @Override public Identifier getTextureLocation(State state) { return state.variant.getTexture(); }
    @Override protected void scale(State state, PoseStack stack) { stack.scale(state.size, state.size, state.size); }
}
