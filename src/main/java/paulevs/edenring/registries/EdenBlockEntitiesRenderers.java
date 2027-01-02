package paulevs.edenring.registries;

import net.neoforged.api.distmarker.Dist;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import paulevs.edenring.blocks.entities.renderers.EdenPortalBlockEntityRenderer;

public class EdenBlockEntitiesRenderers {
	public static void registerRenderers(net.neoforged.neoforge.registries.RegisterEvent event) {
		org.betterx.bclib.registry.BaseBlockEntityRenders.registerBlockEntityRenderer(event, EdenBlockEntities.EDEN_PORTAL, EdenPortalBlockEntityRenderer::new);
	}
}

