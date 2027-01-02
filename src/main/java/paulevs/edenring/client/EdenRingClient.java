package paulevs.edenring.client;

import net.neoforged.neoforge.client.event.RegisterCustomEnvironmentEffectRendererEvent;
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

	public static void registerDimensionEffects(RegisterCustomEnvironmentEffectRendererEvent event) {
		var effects = new EdenDimensionEffects(SKY_RENDERER, CLOUD_RENDERER, WEATHER_RENDERER);
        var id = EdenRing.EDEN_RING_TYPE_KEY.identifier();
        event.registerCloudRenderer(id, effects);
        event.registerSkyboxRenderer(id, effects);
        event.registerWeatherEffectRenderer(id, effects);
	}
	
	public static boolean hasIris() {
		return hasIris;
	}
}

