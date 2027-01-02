package paulevs.edenring.registries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.betterx.wover.feature.api.FeatureManager;
import org.betterx.wover.feature.api.placed.FeaturePlacementBuilder;
import org.betterx.wover.feature.api.placed.BoundPlacedFeatureKey;
import org.betterx.wover.feature.api.placed.PlacedFeatureManager;
import paulevs.edenring.EdenRing;
import paulevs.edenring.blocks.SixSidePlant;
import paulevs.edenring.world.features.basic.*;
import paulevs.edenring.world.features.plants.*;
import paulevs.edenring.world.features.terrain.*;
import paulevs.edenring.world.features.trees.*;

public class EdenFeatures {
	private static final Map<BoundPlacedFeatureKey, net.minecraft.resources.ResourceKey<Feature>> CONFIGURED_KEYS = new HashMap<>();

    public static final BoundPlacedFeatureKey MOSS_LAYER = registerVegetation("moss_layer", new ScatterFeature(Blocks.MOSS_CARPET), 4);
	public static final BoundPlacedFeatureKey EDEN_MOSS_LAYER = registerVegetation("eden_moss_layer", new ScatterFeature(EdenBlocks.EDEN_MOSS), 6);

	public static final BoundPlacedFeatureKey MOSS_FLOOR = registerVegetation(
		"moss_floor",
		new FloorScatterFeature(Blocks.MOSS_BLOCK, EdenBlocks.EDEN_GRASS_BLOCK, Blocks.DIRT), 16
	);
	public static final BoundPlacedFeatureKey COBBLE_FLOOR = registerVegetation(
		"cobble_floor",
		new FloorScatterFeature(Blocks.MOSSY_COBBLESTONE, EdenBlocks.EDEN_GRASS_BLOCK, Blocks.DIRT), 8
	);
	public static final BoundPlacedFeatureKey GRASS_FLOOR = registerVegetation(
		"grass_floor",
		new FloorScatterFeature(EdenBlocks.EDEN_GRASS_BLOCK, true, EdenBlocks.EDEN_MYCELIUM, Blocks.SAND), 6
	);
	public static final BoundPlacedFeatureKey GRAVEL_FLOOR = registerVegetation(
		"gravel_floor",
		new FloorScatterFeature(Blocks.GRAVEL, Blocks.SAND), 6
	);

	public static final BoundPlacedFeatureKey STONE_PILLAR = registerRawGen("stone_pillar", new StonePillar(), 15);

	public static final BoundPlacedFeatureKey SLATE_LAYER = registerChunk("slate_layer", new StoneLayer(Blocks.DEEPSLATE));
	public static final BoundPlacedFeatureKey CALCITE_LAYER = registerChunk("calcite_layer", new StoneLayer(Blocks.CALCITE));
	public static final BoundPlacedFeatureKey TUFF_LAYER = registerChunk("tuff_layer", new StoneLayer(Blocks.TUFF));

	public static final BoundPlacedFeatureKey ORE_MOSSY_COBBLE = registerChunk(
		"ore_mossy_cobble",
		new DepthScatterFeature(Blocks.MOSSY_COBBLESTONE, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF)
	);
	public static final BoundPlacedFeatureKey ORE_COBBLE = registerChunk(
		"ore_cobble",
		new DepthScatterFeature(Blocks.COBBLESTONE, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF)
	);
	public static final BoundPlacedFeatureKey ORE_COAL = registerChunk(
		"ore_coal",
		new DepthScatterFeature(Blocks.COAL_ORE, 20, 5, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF)
	);
	public static final BoundPlacedFeatureKey ORE_IRON = registerChunk(
		"ore_iron",
		new DepthScatterFeature(Blocks.IRON_ORE, 16, 4, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF)
	);
	public static final BoundPlacedFeatureKey ORE_COPPER = registerChunk(
		"ore_copper",
		new DepthScatterFeature(Blocks.COPPER_ORE, 16, 4, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF)
	);
	public static final BoundPlacedFeatureKey ORE_ASTRALLIUM = registerChunk("ore_astrallium",
            new DepthScatterFeature(EdenBlocks.ASTRALLIUM_ORE, 10, 3, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF));
    public static final BoundPlacedFeatureKey ALAESPES_SMALL = registerVegetation("alaespes_small", new ScatterFeature(EdenBlocks.ALAESPES_SMALL, 3), 1);
    public static final BoundPlacedFeatureKey AZALEA_RARE = registerChanced("azalea_rare", Decoration.VEGETAL_DECORATION, new ScatterFeature(Blocks.AZALEA, 2), 14);
    public static final BoundPlacedFeatureKey FLOWERING_AZALEA_RARE = registerChanced("flowering_azalea_rare", Decoration.VEGETAL_DECORATION, new ScatterFeature(Blocks.FLOWERING_AZALEA, 2), 18);
    public static final BoundPlacedFeatureKey ORE_GOLD = registerChunk(
		"ore_gold",
		new DepthScatterFeature(Blocks.GOLD_ORE, 8, 2, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF)
	);

	public static final BoundPlacedFeatureKey LAYERED_IRON = registerChunk(
		"layered_iron",
		new LayeredBulbFeature(new Block[] { Blocks.RAW_IRON_BLOCK, Blocks.IRON_ORE }, 32, 6, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF)
	);
	public static final BoundPlacedFeatureKey LAYERED_COPPER = registerChunk(
		"layered_copper",
		new LayeredBulbFeature(new Block[] { Blocks.RAW_COPPER_BLOCK, Blocks.COPPER_ORE }, 32, 6, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF)
	);
	public static final BoundPlacedFeatureKey LAYERED_GOLD = registerChunk(
		"layered_gold",
		new LayeredBulbFeature(new Block[] { Blocks.RAW_GOLD_BLOCK, Blocks.GOLD_ORE }, 16, 4, Blocks.STONE, Blocks.DEEPSLATE, Blocks.CALCITE, Blocks.TUFF)
	);

	public static final BoundPlacedFeatureKey MYCOTIC_GRASS = registerVegetation("mycotic_grass", new ScatterFeature(EdenBlocks.MYCOTIC_GRASS), 12);
	public static final BoundPlacedFeatureKey GOLDEN_GRASS = registerVegetation("golden_grass", new ScatterFeature(EdenBlocks.GOLDEN_GRASS), 8);
	public static final BoundPlacedFeatureKey BALLOON_MUSHROOM_SMALL = registerVegetation("balloon_mushroom_small", new ScatterFeature(EdenBlocks.BALLOON_MUSHROOM_SMALL), 6);
	public static final BoundPlacedFeatureKey COPPER_GRASS = registerVegetation("copper_grass", new ScatterFeature(EdenBlocks.COPPER_GRASS), 3);
	public static final BoundPlacedFeatureKey IRON_GRASS = registerVegetation("iron_grass", new ScatterFeature(EdenBlocks.IRON_GRASS), 3);
	public static final BoundPlacedFeatureKey GOLD_GRASS = registerVegetation("gold_grass", new ScatterFeature(EdenBlocks.GOLD_GRASS), 3);
	public static final BoundPlacedFeatureKey LONLIX = registerVegetation("lonlix", new ScatterFeature(EdenBlocks.LONLIX), 3);
	public static final BoundPlacedFeatureKey ALAESPES = registerVegetation("alaespes_patch", new DoubleScatterFeature(EdenBlocks.ALAESPES, 5), 3);

	public static final BoundPlacedFeatureKey VIOLUM_DENSE = registerVegetation("violum_dense", new DoubleScatterFeature(EdenBlocks.VIOLUM), 8);
	public static final BoundPlacedFeatureKey VIOLUM_RARE = registerVegetation("violum_rare", new DoubleScatterFeature(EdenBlocks.VIOLUM), 1);
	public static final BoundPlacedFeatureKey TALL_MYCOTIC_GRASS = registerVegetation("tall_mycotic_grass", new DoubleScatterFeature(EdenBlocks.TALL_MYCOTIC_GRASS, 8), 6);
	public static final BoundPlacedFeatureKey LIMPHIUM = registerChanced("limphium", Decoration.VEGETAL_DECORATION, new LimphiumFeature(), 8);
	public static final BoundPlacedFeatureKey TALL_COPPER_GRASS = registerVegetation("tall_copper_grass", new DoubleScatterFeature(EdenBlocks.TALL_COPPER_GRASS, 6), 4);
	public static final BoundPlacedFeatureKey TALL_IRON_GRASS = registerVegetation("tall_iron_grass", new DoubleScatterFeature(EdenBlocks.TALL_IRON_GRASS, 6), 4);
	public static final BoundPlacedFeatureKey TALL_GOLD_GRASS = registerVegetation("tall_gold_grass", new DoubleScatterFeature(EdenBlocks.TALL_GOLD_GRASS, 6), 4);

	public static final BoundPlacedFeatureKey BALLOON_MUSHROOM_TREE = registerVegetation("balloon_mushroom_tree", new BalloonMushroomTreeFeature(), 16);
	public static final BoundPlacedFeatureKey OLD_BALLOON_MUSHROOM_TREE = registerVegetation("old_balloon_mushroom_tree", new OldBalloonMushroomTreeFeature(), 3);
	public static final BoundPlacedFeatureKey AURITIS_TREE = registerVegetation("auritis_tree", new AuritisTreeFeature(), 10);
	public static final BoundPlacedFeatureKey PULSE_TREE = registerVegetation("pulse_tree", new PulseTreeFeature(), 50);
	public static final BoundPlacedFeatureKey BRAIN_TREE = registerVegetation("brain_tree", new BrainTreeFeature(), 8);
	public static final BoundPlacedFeatureKey AQUATUS = registerVegetation("aquatus", new AquatusFeature(), 8);
	public static final BoundPlacedFeatureKey VOLVOX = registerChanced("volvox", Decoration.VEGETAL_DECORATION, new VolvoxFeature(), 3);
	public static final BoundPlacedFeatureKey GRAVILITE_DEBRIS = registerChanced("gravilite_debris", new GraviliteDebrisFeature(), 2);
	public static final BoundPlacedFeatureKey EDEN_VINE = registerVegetation("eden_vine", new VineFeature(), 2);
	public static final BoundPlacedFeatureKey ROOTS = registerVegetation("roots", new RootsFeature(), 4);

	public static final BoundPlacedFeatureKey PARIGNUM = registerVegetation("parignum", new SixSideScatter((SixSidePlant) EdenBlocks.PARIGNUM), 8);
	public static final BoundPlacedFeatureKey TALL_BALLOON_MUSHROOM = registerVegetation("tall_balloon_mushroom", new TallMushroomFeature(), 6);
	public static final BoundPlacedFeatureKey GRAVILITE_CRYSTAL = registerRawGen("gravilite_crystal", new GraviliteCrystalFeature(), 100);
	public static final BoundPlacedFeatureKey SMALL_ISLAND = registerRawGen("small_island", new SmallIslandFeature(), 50);

	private static BoundPlacedFeatureKey registerVegetation(String name, Feature feature, int density) {
		return registerPlaced(name, feature, Decoration.VEGETAL_DECORATION, builder -> builder.onEveryLayerMax(density).onlyInBiome());
	}

	protected static BoundPlacedFeatureKey registerChanced(String name, Feature feature, int chance) {
		return registerChanced(name, Decoration.SURFACE_STRUCTURES, feature, chance);
	}

	private static BoundPlacedFeatureKey registerChanced(String name, Decoration decoration, Feature feature, int chance) {
		return registerPlaced(name, feature, decoration, builder -> builder.onceEvery(chance).squarePlacement().onlyInBiome());
	}

	private static BoundPlacedFeatureKey registerRawGen(String name, Feature feature, int chance) {
		return registerChanced(name, Decoration.RAW_GENERATION, feature, chance);
	}

	public static BoundPlacedFeatureKey registerChunk(String name, Feature feature) {
		return registerPlaced(name, feature, Decoration.UNDERGROUND_DECORATION, builder -> builder.count(1).onlyInBiome());
	}

	private static BoundPlacedFeatureKey registerPlaced(
			String name,
			Feature feature,
			Decoration decoration,
			Function<FeaturePlacementBuilder, FeaturePlacementBuilder> placement
	) {
		Identifier id = EdenRing.makeID(name);
        FeatureManager.register(id, feature.codec());
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.FEATURE, id);
        BoundPlacedFeatureKey placed = PlacedFeatureManager.createKey(id, key).setDecoration(decoration);
        CONFIGURED_KEYS.put(placed, key);
        return placed;
    }

    public static boolean placeInWorld(BoundPlacedFeatureKey key, WorldGenLevel level, BlockPos pos, RandomSource random) {
        Feature feature = level.registryAccess().getOrThrow(CONFIGURED_KEYS.get(key)).value();
        return org.betterx.wover.feature.api.FeatureUtils.placeInWorld(feature, level, pos, random, false);
    }

    public static void register() {}
}
