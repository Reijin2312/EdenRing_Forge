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
import paulevs.edenring.client.environment.weather.LightningAnimation;
import paulevs.edenring.registries.EdenBiomes;

public class EdenWeatherRenderer {
	private static final ResourceLocation LIGHTNING = EdenRing.makeID("textures/environment/lightning.png");
	private SpriteGrid grid = new SpriteGrid(LightningAnimation::new, (biome, random) -> {
		// Check for null biome before accessing biomeKey
		return biome != null && EdenBiomes.BRAINSTORM.equals(biome.biomeKey) ? random.nextInt(3) : 0;
	});

	@SuppressWarnings("resource")
	
	public void render(ClientLevel level, float partialTick, PoseStack poseStack, Camera camera, net.minecraft.client.renderer.LightTexture lightTexture) {

		if (poseStack == null || camera == null || level == null) return;

		// Init

		RenderSystem.enableBlend();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(true);
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		RenderSystem.setShaderTexture(0, LIGHTNING);
		lightTexture.turnOnLightLayer();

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
			grid.render(level, pos, distance << 1 | 1, poseStack, camera, partialTick, null);
		}
		finally {
			poseStack.popPose();
			modelViewStack.popMatrix();
			RenderSystem.applyModelViewMatrix();
		}

		// Finalise

		RenderSystem.enableCull();
		RenderSystem.disableBlend();
		lightTexture.turnOffLightLayer();
	}
}
