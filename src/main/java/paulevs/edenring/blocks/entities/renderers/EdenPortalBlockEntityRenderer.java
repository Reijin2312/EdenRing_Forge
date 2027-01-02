package paulevs.edenring.blocks.entities.renderers;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import paulevs.edenring.EdenRing;
import paulevs.edenring.blocks.entities.EdenPortalBlockEntity;

public class EdenPortalBlockEntityRenderer <T extends EdenPortalBlockEntity> implements BlockEntityRenderer<T, EdenPortalBlockEntityRenderer.State> {
	private static final Identifier PORTAL_RAY_DEEP = EdenRing.makeID("textures/block/portal_ray_deep.png");
	private static final Identifier PORTAL_RAY = EdenRing.makeID("textures/block/portal_ray.png");
	
	public EdenPortalBlockEntityRenderer(Context context) {
		super();
	}
	
	public static final class State extends BlockEntityRenderState {
        float age;
    }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(T entity, State state, float partialTick, Vec3 camera, ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, overlay);
        state.age = entity.getTicks() + partialTick;
    }
    @Override public void submit(State state, PoseStack stack, SubmitNodeCollector nodes, CameraRenderState camera) {
        float deep = (state.age * 0.04F) % 1 + 0.3F;
        float outer = (state.age * 0.025F) % 1;
        nodes.submitCustomGeometry(stack, RenderTypes.beaconBeam(PORTAL_RAY_DEEP, true),
                (pose, consumer) -> renderFaces(consumer, pose.pose(), deep + 1, deep, 0.25F));
        nodes.submitCustomGeometry(stack, RenderTypes.beaconBeam(PORTAL_RAY, true),
                (pose, consumer) -> renderFaces(consumer, pose.pose(), outer + 1, outer, 0.375F));
    }

    private void renderFaces(VertexConsumer consumer, Matrix4f matrix, float v1, float v2, float offset) {
		float xz1 = -offset;
		float xz2 = 1.0F + offset;
		
		consumer.addVertex(matrix, xz2,  0.0F, xz1).setColor(255, 255, 255, 255).setUv(0.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz2,  3.0F, xz1).setColor(255, 255, 255,   0).setUv(0.0F, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz2,  3.0F, xz2).setColor(255, 255, 255,   0).setUv(1.0F, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz2,  0.0F, xz2).setColor(255, 255, 255, 255).setUv(1.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		
		consumer.addVertex(matrix, xz1,  0.0F, xz2).setColor(255, 255, 255, 255).setUv(0.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz1,  3.0F, xz2).setColor(255, 255, 255,   0).setUv(0.0F, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz1,  3.0F, xz1).setColor(255, 255, 255,   0).setUv(1.0F, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz1,  0.0F, xz1).setColor(255, 255, 255, 255).setUv(1.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		
		consumer.addVertex(matrix, xz1,  0.0F,  xz2).setColor(255, 255, 255, 255).setUv(0.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz2,  0.0F,  xz2).setColor(255, 255, 255, 255).setUv(1.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz2,  3.0F,  xz2).setColor(255, 255, 255,   0).setUv(1.0F, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz1,  3.0F,  xz2).setColor(255, 255, 255,   0).setUv(0.0F, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		
		consumer.addVertex(matrix, xz1,  3.0F, xz1).setColor(255, 255, 255,   0).setUv(0.0F, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz2,  3.0F, xz1).setColor(255, 255, 255,   0).setUv(1.0F, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz2,  0.0F, xz1).setColor(255, 255, 255, 255).setUv(1.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
		consumer.addVertex(matrix, xz1,  0.0F, xz1).setColor(255, 255, 255, 255).setUv(0.0F, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(0.0f, 1.0f, 0.0f);
	}
}