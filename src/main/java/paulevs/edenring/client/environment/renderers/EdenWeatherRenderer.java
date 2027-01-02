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
import paulevs.edenring.client.environment.weather.LightningAnimation;
import paulevs.edenring.registries.EdenBiomes;

public class EdenWeatherRenderer {
	private static final Identifier LIGHTNING = EdenRing.makeID("textures/environment/lightning.png");
	private SpriteGrid grid = new SpriteGrid(LightningAnimation::new, (biome, random) -> {
		// Check for null biome before accessing biomeKey
		return biome != null && EdenBiomes.BRAINSTORM.equals(biome.biomeKey) ? random.nextInt(3) : 0;
	});

	@SuppressWarnings("resource")
	
	public void render(ClientLevel level, float partialTick, PoseStack poseStack, Camera camera) {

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
			grid.render(level, pos, distance << 1 | 1, poseStack, camera, partialTick, null, LIGHTNING);
		}
		finally {
			poseStack.popPose();
			}
    }
}
