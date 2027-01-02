package paulevs.edenring.registries;

import net.neoforged.api.distmarker.Dist;

import paulevs.edenring.particles.LeafParticle;
import paulevs.edenring.particles.OscillatingParticle;
import paulevs.edenring.particles.WindParticle;

public class EdenParticleFactories {
	public static void register(net.neoforged.neoforge.registries.RegisterEvent event) {
		org.betterx.bclib.particles.ParticleFactoryRegistry.registerSpriteSet(event, EdenParticles.AURITIS_LEAF_PARTICLE, LeafParticle.ParticleFactory::new);
		org.betterx.bclib.particles.ParticleFactoryRegistry.registerSpriteSet(event, EdenParticles.WIND_PARTICLE, WindParticle.ParticleFactory::new);
		org.betterx.bclib.particles.ParticleFactoryRegistry.registerSpriteSet(event, EdenParticles.YOUNG_VOLVOX, OscillatingParticle.ParticleFactory::new);
	}
}

