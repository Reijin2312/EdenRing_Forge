package paulevs.edenring.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import paulevs.edenring.EdenRing;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "addEnvironmentAttributeLayers", at = @At("RETURN"))
    private void edenLight(EnvironmentAttributeSystem.Builder layers, CallbackInfoReturnable<EnvironmentAttributeSystem.Builder> ci) {
        ClientLevel world = (ClientLevel) (Object) this;
        if (world.dimension() != EdenRing.EDEN_RING_KEY) return;
        ci.getReturnValue().addTimeBasedLayer(EnvironmentAttributes.SKY_LIGHT_FACTOR, (light, time) ->
                (light - 0.2F) * (1.0F - world.getThunderLevel(1.0F) * 5.0F / 16.0F) + 0.2F);
    }
}
