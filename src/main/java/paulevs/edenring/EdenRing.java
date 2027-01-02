package paulevs.edenring;

import org.betterx.wover.core.api.Logger;
import org.betterx.wover.core.api.ModCore;
import org.betterx.wover.state.api.WorldConfig;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import paulevs.edenring.config.Configs;
import paulevs.edenring.registries.EdenBiomes;
import paulevs.edenring.registries.EdenBlocks;
import paulevs.edenring.registries.EdenEntities;
import paulevs.edenring.registries.EdenItems;
import paulevs.edenring.registries.EdenParticles;
import paulevs.edenring.world.EdenPortal;
import paulevs.edenring.world.generator.GeneratorOptions;

public class EdenRing {
public static final String MOD_ID = "edenring";
public static final ModCore C = ModCore.create(MOD_ID);
public static final Logger LOGGER = C.LOG;

public static final ResourceKey<DimensionType> EDEN_RING_TYPE_KEY = ResourceKey.create(Registries.DIMENSION_TYPE, makeID(MOD_ID));
public static final ResourceKey<Level> EDEN_RING_KEY = ResourceKey.create(Registries.DIMENSION, makeID(MOD_ID));
private static final ResourceLocation[] GUIDE_BOOK_LOOT_TABLES = new ResourceLocation[] {
	ResourceLocation.fromNamespaceAndPath("minecraft", "chests/end_city_treasure"),
	ResourceLocation.fromNamespaceAndPath("minecraft", "chests/buried_treasure"),
	ResourceLocation.fromNamespaceAndPath("minecraft", "chests/desert_pyramid"),
	ResourceLocation.fromNamespaceAndPath("minecraft", "chests/jungle_temple"),
	ResourceLocation.fromNamespaceAndPath("minecraft", "chests/pillager_outpost"),
	ResourceLocation.fromNamespaceAndPath("minecraft", "chests/shipwreck_treasure"),
	ResourceLocation.fromNamespaceAndPath("minecraft", "chests/simple_dungeon")
};
	
public void onInitialize() {
  WorldConfig.registerMod(C);

  GeneratorOptions.init();
  EdenBlocks.init();
  EdenBiomes.register();
  EdenEntities.init();
  EdenItems.init();
  EdenParticles.ensureStaticallyLoadedServerside();
  Configs.saveConfigs();

  EdenPortal.init();
  
}

public static void onLootTableLoad(LootTableLoadEvent event) {
  ResourceLocation tableId = event.getName();
  for (ResourceLocation resourceLocation: GUIDE_BOOK_LOOT_TABLES) {
    if (!tableId.equals(resourceLocation)) {
      continue;
    }

    LootPool.Builder builder = LootPool.lootPool();
    builder.setRolls(ConstantValue.exactly(1));
    builder.when(LootItemRandomChanceCondition.randomChance(0.4f));
    builder.add(LootItem.lootTableItem(EdenItems.GUIDE_BOOK));
    event.getTable().addPool(builder.build());
    return;
  }
}

public static ResourceLocation id(String path) { return C.mk(path); }
public static ResourceLocation of(String path) { return C.mk(path); }
public static ResourceLocation makeID(String path) {
  return C.mk(path);
}
}
