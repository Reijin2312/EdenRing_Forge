package paulevs.edenring.client.entities.renderers;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;


import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import paulevs.edenring.entities.EdenPainting;
import paulevs.edenring.paintings.PaintingColorProvider;
import paulevs.edenring.paintings.PaintingInfo;
public class EdenPaintingRenderer extends EntityRenderer<EdenPainting, EdenPaintingRenderer.State> {
	
	private static final int WHITE = 0xFFFFFF;
	
	public EdenPaintingRenderer(EntityRendererProvider.Context context) {
		super(context);
	}
	
	public static final class State extends EntityRenderState {
        PaintingInfo info;
        float rotation;
        int rgb;
    }

    @Override public State createRenderState() { return new State(); }

    @Override public void extractRenderState(EdenPainting painting, State state, float tick) {
        super.extractRenderState(painting, state, tick);
        state.info = painting.getPainting();
        state.rotation = 180.0F - painting.getYRot();
        var provider = state.info.getProvider();
        state.rgb = provider == null ? WHITE : provider.getColor((ClientLevel) painting.level(), painting.blockPosition());
        var cross = painting.getDirection().getCounterClockWise();
        for (int x = 0; x < state.info.getWidth() / 16; x++)
            for (int y = 0; y < state.info.getHeight() / 16; y++)
                state.lightCoords = Math.max(state.lightCoords, net.minecraft.util.LightCoordsUtil.getLightCoords(painting.level(), painting.blockPosition().relative(cross, x).above(y)));
    }

    @Override public void submit(State state, PoseStack stack, SubmitNodeCollector nodes, CameraRenderState camera) {
        super.submit(state, stack, nodes, camera);
        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(state.rotation));
        stack.scale(0.0625F, 0.0625F, 0.0625F);
        nodes.submitCustomGeometry(stack, RenderTypes.entityCutout(state.info.getTexture()), (pose, vertexConsumer) -> {
            Matrix4f pos = pose.pose();
            float dx = state.info.getWidth() * 0.5F;
            float dy = state.info.getHeight() * 0.5F;
            int rgb = state.rgb;
            int light = state.lightCoords;
this.vertex(pos, vertexConsumer, rgb, -dx,  dy, -0.5f, 1, 0, light);
		this.vertex(pos, vertexConsumer, rgb,  dx,  dy, -0.5f, 0, 0, light);
		this.vertex(pos, vertexConsumer, rgb,  dx, -dy, -0.5f, 0, 1, light);
		this.vertex(pos, vertexConsumer, rgb, -dx, -dy, -0.5f, 1, 1, light);
        });
        stack.popPose();
    }

    private void vertex(Matrix4f pos, VertexConsumer vertexConsumer, int rgb, float x, float y, float z, float u, float v, int lightmap) {
		int r = (rgb >> 16) & 255;
		int g = (rgb >> 8) & 255;
		int b = rgb & 255;
		vertexConsumer
			.addVertex(pos, x, y, z)
			.setColor(r, g, b, 255)
			.setUv(u, v)
			.setOverlay(OverlayTexture.NO_OVERLAY)
			.setLight(lightmap)
			.setNormal(0, 0, -1);
	}
}