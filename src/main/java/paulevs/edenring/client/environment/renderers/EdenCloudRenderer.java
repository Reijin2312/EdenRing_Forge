package paulevs.edenring.client.environment.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import org.joml.Matrix4fStack;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.EdenRingClient;
import paulevs.edenring.client.environment.TransformHelper;
import paulevs.edenring.client.environment.animation.SpriteGrid;
import paulevs.edenring.client.environment.weather.CloudAnimation;
public class EdenCloudRenderer {
	private static final ResourceLocation CLOUDS = EdenRing.makeID("textures/environment/clouds.png");
	private SpriteGrid grid = new SpriteGrid(CloudAnimation::new, (biome, random) -> {
		if (biome == null) {
			// Handle null biome case (e.g., return a default value)
			return 0; // Or another appropriate value based on your logic
		}
		float fog = biome.fogDensity;
		if (fog > 1 && random.nextInt(5) > 0) {
			return (int) (random.nextFloat() * fog * 2);
		}
		return random.nextInt(16) == 0 ? 1 : 0;
	});


	
	@SuppressWarnings("resource")
	
	public void render(ClientLevel level, float partialTick, PoseStack poseStack, Camera camera, org.joml.Matrix4f projection) {
		
		if (poseStack == null || camera == null || level == null) return;
		
		// Init
		
		RenderSystem.enableBlend();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(true);
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.setShaderTexture(0, CLOUDS);
		RenderSystem.defaultBlendFunc();
		
		// Start
		
		Minecraft minecraft = Minecraft.getInstance();
		Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
		modelViewStack.pushMatrix();
		modelViewStack.rotateY((float) Math.PI);
		RenderSystem.applyModelViewMatrix();
		try {
			poseStack.pushPose();
			if (minecraft.options.bobView().get() && EdenRingClient.hasIris()) {
				TransformHelper.fixBobbing(poseStack, minecraft.player, partialTick);
			}

			ChunkPos pos = camera.getEntity().chunkPosition();
			int distance = Minecraft.getInstance().options.renderDistance().get();
			var frustum = new net.minecraft.client.renderer.culling.Frustum(poseStack.last().pose(), projection);
            frustum.prepare(camera.getPosition().x, camera.getPosition().y, camera.getPosition().z);
            grid.render(level, pos, distance << 1 | 1, poseStack, camera, partialTick, frustum);
		}
		finally {
			poseStack.popPose();
			modelViewStack.popMatrix();
			RenderSystem.applyModelViewMatrix();
		}
		
		// Finalise
		
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
	}
}
