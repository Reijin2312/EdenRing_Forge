package paulevs.edenring.client;

import net.neoforged.fml.ModList;
import paulevs.edenring.EdenRing;
import paulevs.edenring.client.environment.renderers.EdenCloudRenderer;
import paulevs.edenring.client.environment.renderers.EdenDimensionEffects;
import paulevs.edenring.client.environment.renderers.EdenSkyRenderer;
import paulevs.edenring.client.environment.renderers.EdenWeatherRenderer;
import paulevs.edenring.config.Configs;

public final class EdenRingClient {
	public static final EdenClientConfig CLIENT_CONFIG = Configs.CLIENT_CONFIG;
	private static final EdenSkyRenderer SKY_RENDERER = new EdenSkyRenderer();
	private static final EdenCloudRenderer CLOUD_RENDERER = new EdenCloudRenderer();
	private static final EdenWeatherRenderer WEATHER_RENDERER = new EdenWeatherRenderer();
	private static boolean hasIris;

	private EdenRingClient() {
	}

	public static void onInitializeClient() {
		Configs.saveConfigs();
		hasIris = ModList.get().isLoaded("iris") || ModList.get().isLoaded("oculus");
	}

	public static void registerDimensionEffects(net.neoforged.neoforge.registries.RegisterEvent event) {
		var effects = new EdenDimensionEffects(SKY_RENDERER, CLOUD_RENDERER, WEATHER_RENDERER);
        var id = EdenRing.EDEN_RING_TYPE_KEY.identifier();
        event.register(net.neoforged.neoforge.client.registries.NeoForgeClientRegistries.Keys.CUSTOM_CLOUDS_RENDERER, id, () -> effects);
        event.register(net.neoforged.neoforge.client.registries.NeoForgeClientRegistries.Keys.CUSTOM_SKYBOX_RENDERER, id, () -> effects);
        event.register(net.neoforged.neoforge.client.registries.NeoForgeClientRegistries.Keys.CUSTOM_WEATHER_EFFECT_RENDERER, id, () -> effects);
	}
	
	public static boolean hasIris() {
		return hasIris;
	}
}

