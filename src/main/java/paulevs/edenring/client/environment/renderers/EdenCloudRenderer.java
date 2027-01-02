package paulevs.edenring.client.environment.renderers;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import org.joml.Matrix4fStack;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.EdenRingClient;
import paulevs.edenring.client.environment.TransformHelper;
import paulevs.edenring.client.environment.animation.SpriteGrid;
import paulevs.edenring.client.environment.weather.CloudAnimation;
public class EdenCloudRenderer {
	private static final Identifier CLOUDS = EdenRing.makeID("textures/environment/clouds.png");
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
		
		Minecraft minecraft = Minecraft.getInstance();
        try {
			poseStack.pushPose();
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180));
			if (minecraft.options.bobView().get() && EdenRingClient.hasIris()) {
				TransformHelper.fixBobbing(poseStack, minecraft.player, partialTick);
			}

			ChunkPos pos = camera.entity().chunkPosition();
			int distance = Minecraft.getInstance().options.renderDistance().get();
			var frustum = new net.minecraft.client.renderer.culling.Frustum(poseStack.last().pose(), projection);
            frustum.prepare(camera.position().x, camera.position().y, camera.position().z);
            grid.render(level, pos, distance << 1 | 1, poseStack, camera, partialTick, frustum, CLOUDS);
		}
		finally {
			poseStack.popPose();
			}
    }
}
