package paulevs.edenring.client.environment.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.*;
import org.joml.Matrix4f;

public record EdenDimensionEffects(EdenSkyRenderer sky, EdenCloudRenderer clouds, EdenWeatherRenderer weather)
        implements CustomSkyboxRenderer, CustomCloudsRenderer, CustomWeatherEffectRenderer {
    @Override public boolean renderSky(com.mojang.renderpearl.api.commands.RenderPass pass, LevelRenderState state, SkyRenderState skyState, org.joml.Matrix4fc view) {
        var client = Minecraft.getInstance();
        ScopedValue.where(EdenMesh.ACTIVE_PASS, pass).run(() -> sky.render(client.level, client.getDeltaTracker().getGameTimeDeltaPartialTick(false), new Matrix4f(view)));
        return true;
    }

    @Override public boolean renderClouds(LevelRenderState state, CloudStatus status, org.joml.Matrix4fc view, com.mojang.renderpearl.api.commands.RenderPass pass) {
        var client = Minecraft.getInstance();
        var stack = new PoseStack();
        stack.mulPose(new Matrix4f(view));
        ScopedValue.where(EdenMesh.ACTIVE_PASS, pass).run(() -> clouds.render(client.level, client.getDeltaTracker().getGameTimeDeltaPartialTick(false), stack,
                client.gameRenderer.mainCamera(), state.cameraRenderState.projectionMatrix));
        return true;
    }

    @Override public boolean renderSnowAndRain(LevelRenderState state, WeatherRenderState weatherState, Vec3 pos, net.minecraft.client.renderer.oit.OitStage stage, com.mojang.renderpearl.api.commands.RenderPass pass) {
        var client = Minecraft.getInstance();
        var stack = new PoseStack();
        stack.rotate(new org.joml.Quaternionf(client.gameRenderer.mainCamera().rotation()).conjugate());
        ScopedValue.where(EdenMesh.ACTIVE_PASS, pass).run(() -> weather.render(client.level, client.getDeltaTracker().getGameTimeDeltaPartialTick(false), stack, client.gameRenderer.mainCamera()));
        return true;
    }
}
