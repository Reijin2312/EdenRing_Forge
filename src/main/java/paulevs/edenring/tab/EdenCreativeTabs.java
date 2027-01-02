package paulevs.edenring.tab;

import org.betterx.wover.tabs.api.CreativeTabs;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.RegisterEvent;
import paulevs.edenring.EdenRing;
import paulevs.edenring.registries.EdenBlocks;

public class EdenCreativeTabs {
    private static boolean registered;

    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
            return;
        }
        if (registered) {
            return;
        }
        registered = true;

        CreativeTabs
                .start(EdenRing.C)
                .createTab("eden")
                .setPredicate(item -> true)
                .setIcon(EdenBlocks.VOLVOX_BLOCK)
                .buildAndAdd()
                .processRegistries()
                .registerAllTabs();
    }

    private EdenCreativeTabs() {
    }
}
