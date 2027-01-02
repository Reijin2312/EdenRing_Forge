package paulevs.edenring.client.environment.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.*;
import org.joml.Matrix4f;

public record EdenDimensionEffects(EdenSkyRenderer sky, EdenCloudRenderer clouds, EdenWeatherRenderer weather)
        implements CustomSkyboxRenderer, CustomCloudsRenderer, CustomWeatherEffectRenderer {
    @Override public boolean renderSky(LevelRenderState state, SkyRenderState skyState, Matrix4f view, Runnable setupFog) {
        var client = Minecraft.getInstance();
        setupFog.run();
        sky.render(client.level, client.getDeltaTracker().getGameTimeDeltaPartialTick(false), view);
        return true;
    }

    @Override public boolean renderClouds(LevelRenderState state, Vec3 pos, CloudStatus status, int color, float height, Matrix4f view) {
        var client = Minecraft.getInstance();
        var stack = new PoseStack();
        stack.mulPose(view);
        clouds.render(client.level, client.getDeltaTracker().getGameTimeDeltaPartialTick(false), stack,
                client.gameRenderer.getMainCamera(), client.gameRenderer.getProjectionMatrix(client.options.fov().get()));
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
