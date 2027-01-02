package paulevs.edenring;

import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;
import paulevs.edenring.paintings.EdenPaintings;
import paulevs.edenring.registries.EdenBlockEntities;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenEntities;
import paulevs.edenring.registries.EdenFeatures;
import paulevs.edenring.registries.EdenItems;
import paulevs.edenring.registries.EdenParticles;
import paulevs.edenring.registries.EdenSounds;
import paulevs.edenring.tab.EdenCreativeTabs;
import paulevs.edenring.world.generator.EdenBiomeSource;

@Mod(EdenRing.MOD_ID)
public class EdenRingForge {
    private final EdenRing edenRing = new EdenRing();

    public EdenRingForge(IEventBus modBus) {
        EdenRing.C.registerDatapackListener(modBus);

        modBus.addListener(EventPriority.HIGHEST, this::ensureBlocksLoaded);
        modBus.addListener(EdenEntities::onRegister);
        modBus.addListener(EdenEntities::onRegisterAttributes);
        modBus.addListener(EdenBlockEntities::onRegister);
        modBus.addListener(EdenSounds::onRegister);
        modBus.addListener(EdenParticles::onRegister);
        modBus.addListener(EventPriority.HIGHEST, this::registerFeatures);
        modBus.addListener(EventPriority.HIGHEST, this::ensureItemsLoaded);
        modBus.addListener(this::registerBiomeSourceCodec);
        modBus.addListener(RegisterEvent.class, EdenCreativeTabs::onRegister);
        modBus.addListener(this::onCommonSetup);

        org.betterx.wover.block.api.BlockRegistry.hook(modBus);
        org.betterx.wover.item.api.ItemRegistry.hook(modBus);

        NeoForge.EVENT_BUS.addListener(EdenRing::onLootTableLoad);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            EdenPaintings.init();
            edenRing.onInitialize();
        });
    }

    private void ensureBlocksLoaded(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.BLOCK)) {
            return;
        }
        EdenBlocks.getBlockRegistry();
    }

    private void ensureItemsLoaded(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.ITEM)) {
            return;
        }
        EdenItems.getItemRegistry();
        EdenEntities.registerSpawnEggs();
    }

    private void registerFeatures(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.FEATURE_TYPE)) {
            return;
        }
        EdenFeatures.register();
    }

    private void registerBiomeSourceCodec(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.BIOME_SOURCE)) {
            return;
        }
        event.register(Registries.BIOME_SOURCE, helper -> helper.register(EdenRing.makeID("biome_source"), EdenBiomeSource.CODEC));
    }
}
