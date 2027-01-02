package paulevs.edenring.mixin.client;

import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import paulevs.edenring.EdenRing;

@Mixin(SkyRenderer.class)
abstract class SkyRendererMixin {
    // RenderPearl cannot upload a texture while the sky pass is open.
    @Inject(method = "<init>", at = @At("TAIL"))
    private void edenLoadTextures(TextureManager textures, AtlasManager atlases, com.mojang.blaze3d.pipeline.RenderTarget target, CallbackInfo ci) {
        for (String name : java.util.List.of("planet", "moon", "rings_soft", "rings", "horizon_bw", "horizon",
                "nebula_1", "nebula_2", "stars", "sun_fade", "sun", "clouds", "lightning")) {
            textures.getTexture(EdenRing.makeID("textures/environment/" + name + ".png"));
        }
    }
}
