package paulevs.edenring.client.environment.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.level.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.*;
import org.joml.Matrix4f;

public record EdenDimensionEffects(EdenSkyRenderer sky, EdenCloudRenderer clouds, EdenWeatherRenderer weather)
        implements CustomSkyboxRenderer, CustomCloudsRenderer, CustomWeatherEffectRenderer {
    @Override public boolean renderSky(LevelRenderState state, SkyRenderState skyState, org.joml.Matrix4fc view, Runnable setupFog) {
        var client = Minecraft.getInstance();
        setupFog.run();
        sky.render(client.level, client.getDeltaTracker().getGameTimeDeltaPartialTick(false), new Matrix4f(view));
        return true;
    }

    @Override public boolean renderClouds(LevelRenderState state, Vec3 pos, CloudStatus status, int color, float height, int range, org.joml.Matrix4fc view) {
        var client = Minecraft.getInstance();
        var stack = new PoseStack();
        stack.mulPose(new Matrix4f(view));
        clouds.render(client.level, client.getDeltaTracker().getGameTimeDeltaPartialTick(false), stack,
                client.gameRenderer.getMainCamera(), state.cameraRenderState.projectionMatrix);
        return true;
    }

    @Override public boolean renderSnowAndRain(LevelRenderState state, WeatherRenderState weatherState, MultiBufferSource buffers, Vec3 pos) {
        var client = Minecraft.getInstance();
        var stack = new PoseStack();
        stack.mulPose(new org.joml.Quaternionf(client.gameRenderer.getMainCamera().rotation()).conjugate());
        weather.render(client.level, client.getDeltaTracker().getGameTimeDeltaPartialTick(false), stack, client.gameRenderer.getMainCamera());
        return true;
    }
}
