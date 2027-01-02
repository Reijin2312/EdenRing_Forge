package paulevs.edenring.client.entities.renderers;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;


import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import paulevs.edenring.entities.LightningRayEntity;
public class LightningRayRenderer extends EntityRenderer<LightningRayEntity, LightningRayRenderer.State> {
	private static final Identifier GUARDIAN_BEAM_LOCATION = Identifier.withDefaultNamespace("textures/entity/guardian_beam.png");
	private static final RenderType BEAM_RENDER_TYPE = RenderTypes.entityTranslucent(GUARDIAN_BEAM_LOCATION);
	private static final Vec3 SIDE = new Vec3(1, 0, 0);
	private static final Vec3 UP = new Vec3(0, 1, 0);
	private static final int COLOR = 15728880;
	
	public LightningRayRenderer(Context context) {
		super(context);
		this.shadowRadius = 0.0F;
	}
	
	public static final class State extends EntityRenderState {
        Vec3 axis;
    }
    @Override public State createRenderState() { return new State(); }
    @Override public void extractRenderState(LightningRayEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.axis = entity.getDir();
    }

    @Override public void submit(State state, PoseStack poseStack, SubmitNodeCollector nodes, CameraRenderState camera) {
        super.submit(state, poseStack, nodes, camera);
        Vec3 axis = state.axis;
        if (axis == null || axis.lengthSqr() == 0) return;
        float time = -state.ageInTicks * 0.75F;
        float dv = (float) axis.length() + time;
		Vec3 side = axis.y == 1 || axis.y == -1 ? SIDE : axis.cross(UP).normalize();
		float x1 = (float) side.x * 0.25F;
		float y1 = (float) side.y * 0.25F;
		float z1 = (float) side.z * 0.25F;
		float x2 = (float) axis.x - x1;
		float y2 = (float) axis.y - y1;
		float z2 = (float) axis.z - z1;
		float x3 = (float) axis.x + x1;
		float y3 = (float) axis.y + y1;
		float z3 = (float) axis.z + z1;
		
		nodes.submitCustomGeometry(poseStack, BEAM_RENDER_TYPE, (lastPose, vertexConsumer) -> {
            Matrix4f pose = lastPose.pose();
		vertex(vertexConsumer, pose, -x1, y1, -z1, 0.0F, time);
		vertex(vertexConsumer, pose,  x2, y2,  z2, 0.0F,   dv);
		vertex(vertexConsumer, pose,  x3, y3,  z3, 0.5F,   dv);
		vertex(vertexConsumer, pose,  x1, y1,  z1, 0.5F, time);
		
        });
    }

    private void vertex(VertexConsumer vertexConsumer, Matrix4f pose, float x, float y, float z, float u, float v) {
		vertexConsumer
				.addVertex(pose, x, y, z)
				.setColor(255, 255, 255, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(COLOR)
				.setNormal(0, 1, 0);
	}
}
