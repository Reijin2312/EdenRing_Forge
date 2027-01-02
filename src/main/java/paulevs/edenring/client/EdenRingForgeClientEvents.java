package paulevs.edenring.client;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import paulevs.edenring.EdenRing;
import paulevs.edenring.registries.EdenBlockEntitiesRenderers;
import paulevs.edenring.registries.EdenEntitiesRenderers;
import paulevs.edenring.registries.EdenParticleFactories;

@EventBusSubscriber(modid = EdenRing.MOD_ID, value = Dist.CLIENT)
public final class EdenRingForgeClientEvents {
    private EdenRingForgeClientEvents() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(EdenRingClient::onInitializeClient);
    }

    @SubscribeEvent
    public static void registerRenderers(net.neoforged.neoforge.registries.RegisterEvent event) {
        if (event.getRegistryKey().equals(net.minecraft.client.core.registries.ClientRegistries.ENTITY_RENDERER)) EdenEntitiesRenderers.registerRenderers(event);
        if (event.getRegistryKey().equals(net.minecraft.client.core.registries.ClientRegistries.BLOCK_ENTITY_RENDERER)) EdenBlockEntitiesRenderers.registerRenderers(event);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        EdenEntitiesRenderers.registerLayerDefinitions(event);
    }

    @SubscribeEvent
    public static void registerParticleProviders(net.neoforged.neoforge.registries.RegisterEvent event) {
        if (event.getRegistryKey().equals(net.minecraft.client.core.registries.ClientRegistries.PARTICLE_PROVIDER)) EdenParticleFactories.register(event);
    }

    @SubscribeEvent
    public static void registerDimensionEffects(net.neoforged.neoforge.registries.RegisterEvent event) {
        EdenRingClient.registerDimensionEffects(event);
    }

    @SubscribeEvent
    public static void registerPipelines(net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent event) {
        paulevs.edenring.client.environment.renderers.EdenMesh.register(event);
    }
}
