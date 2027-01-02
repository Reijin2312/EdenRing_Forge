package paulevs.edenring;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.*;
import net.minecraft.core.Holder;
import java.util.function.Consumer;
import net.minecraft.resources.*;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import paulevs.edenring.registries.*;
import paulevs.edenring.world.EdenPortal;
import paulevs.edenring.world.GravityController;
import java.util.*;

@net.neoforged.fml.common.EventBusSubscriber(modid="edenring")
public class EdenTests {
    private static final String TEMPLATE = "empty";
    private static Identifier id(String path) { return EdenRing.makeID(path); }

    @net.neoforged.bus.api.SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        if (Boolean.getBoolean("edenring.clientTest") || System.getProperty("edenring.network") != null) return;
        var env = event.registerEnvironment(id("eden"), new TestEnvironmentDefinition.AllOf());
        register(event, env, "portal", EdenTests::portal);
        register(event, env, "gravity", EdenTests::gravity);
        register(event, env, "equipment", EdenTests::equipment);
        register(event, env, "ore", EdenTests::ore);
        register(event, env, "mobs", EdenTests::mobs);
        register(event, env, "resources", EdenTests::resources);
        register(event, env, "harvest", EdenTests::harvest);
        register(event, env, "woodendoors", EdenTests::woodenDoors);
        register(event, env, "limphium", EdenTests::limphium);
        register(event, env, "braintree", EdenTests::brainTree);
        register(event, env, "gravilite", EdenTests::gravilite);
        register(event, env, "paintings", EdenTests::paintings);
        register(event, env, "growaquatus", EdenTests::growAquatus);
        register(event, env, "growauritis", EdenTests::growAuritis);
        register(event, env, "growpulse", EdenTests::growPulse);
        register(event, env, "growballoon", EdenTests::growBalloon);
        register(event, env, "mushroomharvest", EdenTests::mushroomHarvest);
        register(event, env, "plantdrops", EdenTests::plantDrops);
        register(event, env, "coloredblocks", EdenTests::coloredBlocks);
        register(event, env, "tools", EdenTests::tools);
        register(event, env, "weapon", EdenTests::weapon);
        register(event, env, "diskwingvariants", EdenTests::diskwingVariants);
        register(event, env, "lightning", EdenTests::lightning);
        register(event, env, "featurematrix", EdenTests::featureMatrix);
        register(event, env, "portalphysics", EdenTests::portalPhysics);
        register(event, env, "itemgravity", EdenTests::itemGravity);
        register(event, env, "grazing", EdenTests::grazing);
        register(event, env, "compost", EdenTests::compost);
        register(event, env, "mobloot", EdenTests::mobLoot);
        register(event, env, "wallslide", EdenTests::wallSlide);
    }

    private static void register(
            RegisterGameTestsEvent event,
            Holder<TestEnvironmentDefinition<?>> environment,
            String name,
            Consumer<GameTestHelper> test
    ) {
        TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(environment, id(TEMPLATE), 200, 0, true);
        event.registerTest(id(name), new DirectTestInstance(data, test));
    }

    private static final class DirectTestInstance extends GameTestInstance {
        private final Consumer<GameTestHelper> test;

        private DirectTestInstance(TestData<Holder<TestEnvironmentDefinition<?>>> data, Consumer<GameTestHelper> test) {
            super(data);
            this.test = test;
        }

        @Override
        public void run(GameTestHelper helper) {
            test.accept(helper);
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return FunctionGameTestInstance.CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Eden Ring");
        }
    }

    private static ItemStack example(Ingredient i) {
        return i.items().findFirst().orElseThrow().value().getDefaultInstance();
    }

    public static void portal(GameTestHelper h) {
        var world = h.getLevel();
        var center = h.absolutePos(new BlockPos(4, 3, 4));
        EdenPortal.buildPortal(world, center);
        h.assertTrue(EdenPortal.checkOldPortal(world, center), "Broken portal");
        EdenPortal.destroyPortal(world, center);
        h.assertTrue(EdenPortal.checkNewPortal(world, center), "Broken frame");
        var gold = center.below();
        var hit = new BlockHitResult(Vec3.atCenterOf(gold), Direction.UP, gold, false);
        var flint = Items.FLINT_AND_STEEL.getDefaultInstance();
        flint.getItem().useOn(new UseOnContext(world, null, net.minecraft.world.InteractionHand.MAIN_HAND, flint, hit));
        h.assertTrue(EdenPortal.checkOldPortal(world, center), "Ignition failed");
        world.destroyBlock(center.offset(2, 1, 2), false);
        h.runAfterDelay(20, () -> {
            h.assertTrue(!world.getBlockState(center).is(EdenBlocks.PORTAL_CENTER), "Broken portal still active");
            h.succeed();
        });
    }

    public static void gravity(GameTestHelper h) {
        var pos = new BlockPos(2, 1, 2);
        var worm = h.spawn(EdenEntities.LIL_WORM, pos.above());
        h.setBlock(pos, EdenBlocks.GRAVILITE_BLOCK);
        h.assertTrue(GravityController.getGraviliteMultiplier(worm) < 0.3, "Gravilite");
        h.setBlock(pos, EdenBlocks.GRAVITY_COMPRESSOR);
        h.setBlock(pos.east(), Blocks.REDSTONE_BLOCK);
        h.assertTrue(GravityController.getCompressorMultiplier(worm) < 0, "Inversion");
        h.setBlock(pos.east(), Blocks.AIR);
        h.assertTrue(GravityController.getCompressorMultiplier(worm) == 1, "Power removal");
        h.succeed();
    }

    public static void equipment(GameTestHelper h) {
        var ingot = EdenItems.ASTRALLIUM_INGOT.getDefaultInstance();
        var expected = Map.of("helmet",374,"chestplate",544,"leggings",510,"boots",442);
        for (String id : List.of("helmet","chestplate","leggings","boots","axe","pickaxe","shovel","sword","hoe")) {
            var key = EdenRing.makeID("astrallium_" + id);
            var item = BuiltInRegistries.ITEM.getValue(key);
            var stack = item.getDefaultInstance();
            h.assertTrue(stack.getMaxDamage() == expected.getOrDefault(id, 1792), "Durability " + key + " " + stack.getMaxDamage());
            h.assertTrue(stack.isValidRepairItem(ingot), "Repair " + key);
            var recipe = (ShapedRecipe) h.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE,key)).orElseThrow().value();
            var grid = CraftingInput.of(recipe.getWidth(), recipe.getHeight(), recipe.getIngredients().stream()
                    .map(i -> i.map(EdenTests::example).orElse(ItemStack.EMPTY)).toList());
            h.assertTrue(recipe.matches(grid,h.getLevel()) && recipe.assemble(grid).is(item), "Crafting " + key);
        }
        h.succeed();
    }

    public static void ore(GameTestHelper h) {
        var pos = new BlockPos(1,1,1);
        h.setBlock(pos, EdenBlocks.ASTRALLIUM_ORE);
        var pick = EdenItems.ASTRALLIUM_PICKAXE.getDefaultInstance();
        h.assertTrue(pick.isCorrectToolForDrops(h.getBlockState(pos)), "Ore not mineable");
        var drops = Block.getDrops(h.getBlockState(pos), h.getLevel(), h.absolutePos(pos), null, null, pick);
        h.assertTrue(drops.size() == 1 && drops.getFirst().is(EdenItems.ASTRALLIUM), "Ore loot");
        var input = new SingleRecipeInput(drops.getFirst());
        var recipe = h.getLevel().getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, h.getLevel()).orElseThrow();
        h.assertTrue(recipe.value().assemble(input).is(EdenItems.ASTRALLIUM_INGOT), "Smelting");
        h.succeed();
    }

    public static void mobs(GameTestHelper h) {
        boolean enabled = !Boolean.getBoolean("edenring.noDiskwing");
        h.assertTrue(paulevs.edenring.config.Configs.ENTITY_CONFIG.getBooleanRoot("diskwing",true) == enabled, "Wrong Diskwing config");
        boolean allowed = net.minecraft.world.entity.SpawnPlacements.checkSpawnRules(EdenEntities.DISKWING, h.getLevel(),
                net.minecraft.world.entity.EntitySpawnReason.NATURAL, h.absolutePos(new BlockPos(320,3,320)),h.getLevel().getRandom());
        h.assertTrue(allowed == enabled, "Natural Diskwing spawning " + allowed);
        var worm = h.spawn(EdenEntities.LIL_WORM, new BlockPos(2,2,2));
        var diskwing = h.spawn(EdenEntities.DISKWING, new BlockPos(3,3,3));
        h.runAfterDelay(12, () -> {
            for (var mob : List.of(worm, diskwing)) {
                h.assertTrue(mob.isAlive() && mob.tickCount >= 10, "Mob not ticking " + mob);
                h.assertTrue((SpawnEggItem.byId(mob.getType()).isPresent()) == (mob == worm || enabled), "Spawn egg " + mob);
            }
            h.succeed();
        });
    }

    public static void resources(GameTestHelper h) {
        if (Boolean.getBoolean("edenring.verifyJar")) {
            var origin = EdenRing.class.getProtectionDomain().getCodeSource().getLocation().toString();
            System.out.println("Eden Ring code source " + origin);
            h.assertTrue(origin.contains(".jar"), "Not testing the jar " + origin);
        }
        var access = h.getLevel().registryAccess();
        for (var registry : List.of(Registries.BIOME, Registries.FEATURE, Registries.PLACED_FEATURE)) {
            var entries = access.lookupOrThrow(registry).keySet().stream().filter(key -> key.getNamespace().equals("edenring")).toList();
            h.assertTrue(entries.size() >= 13, "Missing " + registry + " " + entries);
        }
        var manager = h.getLevel().getServer().getRecipeManager();
        var files = h.getLevel().getServer().getResourceManager().listResources("recipe", id ->
                id.getNamespace().equals("edenring") && id.getPath().endsWith(".json"));
        h.assertTrue(files.size() >= 165, "Missing recipes");
        for (var file : files.keySet()) {
            var key = file.withPath(path -> path.substring(7, path.length()-5));
            var recipe = manager.byKey(ResourceKey.create(Registries.RECIPE,key)).orElseThrow().value();
            var ingredients = recipe.placementInfo().ingredients();
            if (recipe instanceof CraftingRecipe crafting) {
                var in = crafting instanceof ShapedRecipe shaped ? shaped.getIngredients().stream()
                        .map(i -> i.map(EdenTests::example).orElse(ItemStack.EMPTY)).toList() :
                        ingredients.stream().map(EdenTests::example).toList();
                int width = crafting instanceof ShapedRecipe shape ? shape.getWidth() : Math.min(3, in.size());
                var grid = new ArrayList<>(in);
                while (grid.size() % width != 0) grid.add(ItemStack.EMPTY);
                var input = CraftingInput.of(width, grid.size()/width, grid);
                h.assertTrue(crafting.matches(input,h.getLevel()) && !crafting.assemble(input).isEmpty(), "Crafting failed " + key);
            }
            for (var ingredient : ingredients)
                h.assertTrue(ingredient.items().findAny().isPresent(), "Missing ingredient " + key);
        }
        h.succeed();
    }

    public static void harvest(GameTestHelper h) {
        var shelf = BuiltInRegistries.BLOCK.getValue(EdenRing.makeID("auritis_bookshelf"));
        var books = Block.getDrops(shelf.defaultBlockState(), h.getLevel(), h.absolutePos(new BlockPos(2, 2, 2)), null, null, ItemStack.EMPTY);
        h.assertTrue(books.size() == 1 && books.getFirst().is(Items.BOOK) && books.getFirst().getCount() == 3, "Bookshelf drops " + books);
        var tall = EdenBlocks.TALL_MYCOTIC_GRASS;
        var testPos = h.absolutePos(new BlockPos(2, 2, 2));
        var empty = Block.getDrops(tall.defaultBlockState(), h.getLevel(), testPos, null, null, ItemStack.EMPTY);
        h.assertTrue(empty.isEmpty(), "Bare hand should not harvest tall mycotic grass");
        var sheared = Block.getDrops(tall.defaultBlockState(), h.getLevel(), testPos, null, null, Items.SHEARS.getDefaultInstance());
        h.assertTrue(sheared.size() == 1 && sheared.getFirst().is(tall.asItem()), "Missing sheared tall mycotic grass");
        var pos = new BlockPos(4,2,4);
        h.setBlock(pos.below(), EdenBlocks.EDEN_GRASS_BLOCK);
        h.setBlock(pos, EdenBlocks.ALAESPES_SMALL);
        var drops = Block.getDrops(h.getBlockState(pos), h.getLevel(), h.absolutePos(pos), null, null, Items.SHEARS.getDefaultInstance());
        h.assertTrue(drops.size() == 1 && drops.getFirst().is(EdenBlocks.ALAESPES.asItem()), "Small Alaespes harvest");
        h.setBlock(pos, Blocks.AIR);
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        player.setItemInHand(hand, EdenItems.ASTRALLIUM_HOE.getDefaultInstance());
        var ground = h.absolutePos(pos.below());
        var hit = new BlockHitResult(Vec3.atCenterOf(ground), Direction.UP, ground, false);
        player.getItemInHand(hand).useOn(new UseOnContext(player,hand,hit));
        h.assertBlockPresent(Blocks.FARMLAND,pos.below());
        h.succeed();
    }

    public static void woodenDoors(GameTestHelper h) {
        var pos = new BlockPos(2,2,2);
        for (String wood : List.of("auritis","brain_tree","pulse_tree","balloon_mushroom")) {
            var door = BuiltInRegistries.BLOCK.getValue(EdenRing.makeID(wood+"_door"));
            var state = door.defaultBlockState();
            var lower = Block.getDrops(state, h.getLevel(), h.absolutePos(pos), null, null, ItemStack.EMPTY);
            var upper = Block.getDrops(state.setValue(net.minecraft.world.level.block.DoorBlock.HALF,
                    net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), h.getLevel(), h.absolutePos(pos.above()), null, null, ItemStack.EMPTY);
            h.assertTrue(lower.size() == 1 && lower.getFirst().is(door.asItem()) && upper.isEmpty(), "Door drops " + wood);
        }
        h.succeed();
    }

    public static void limphium(GameTestHelper h) {
        var pos = new BlockPos(4,2,4);
        h.setBlock(pos.below(), EdenBlocks.EDEN_GRASS_BLOCK);
        h.setBlock(pos, EdenBlocks.LIMPHIUM_SAPLING);
        var sapling = (paulevs.edenring.blocks.LimphiumSapling) EdenBlocks.LIMPHIUM_SAPLING;
        h.setBlock(pos.above(), Blocks.STONE);
        sapling.performBonemeal(h.getLevel(),h.getLevel().getRandom(),h.absolutePos(pos),h.getBlockState(pos),net.minecraft.world.level.block.BonemealSource.INTERACTION);
        h.assertBlockPresent(sapling, pos);
        h.setBlock(pos.above(), Blocks.AIR);
        sapling.performBonemeal(h.getLevel(),h.getLevel().getRandom(),h.absolutePos(pos),h.getBlockState(pos),net.minecraft.world.level.block.BonemealSource.INTERACTION);
        h.assertBlockPresent(EdenBlocks.LIMPHIUM,pos);
        h.assertBlockPresent(EdenBlocks.LIMPHIUM,pos.above());
        h.succeed();
    }

    public static void brainTree(GameTestHelper h) {
        var pos = new BlockPos(3,2,3);
        for (var block : List.of(EdenBlocks.BRAIN_TREE_BLOCK_COPPER, EdenBlocks.BRAIN_TREE_BLOCK_IRON, EdenBlocks.BRAIN_TREE_BLOCK_GOLD)) {
            h.setBlock(pos,block);
            h.setBlock(pos.east(),Blocks.REDSTONE_BLOCK);
            h.assertTrue(h.getBlockState(pos).getValue(paulevs.edenring.blocks.BrainTreeBlock.ACTIVE), "Activation " + block);
            h.setBlock(pos.east(),Blocks.AIR);
            h.assertTrue(h.getBlockState(pos).equals(block.defaultBlockState()), "Reset " + block);
        }
        h.succeed();
    }

    public static void gravilite(GameTestHelper h) {
        var world = h.getLevel();
        var shard = EdenBlocks.GRAVILITE_SHARDS.asItem().getDefaultInstance();
        var input = CraftingInput.of(2, 2, Collections.nCopies(4, shard));
        var recipes = world.getServer().getRecipeManager().getRecipes().stream().filter(r -> r.value() instanceof CraftingRecipe c && c.matches(input,world)).toList();
        h.assertTrue(recipes.size() == 1, "Conflicting gravilite recipes " + recipes);
        var block = ((CraftingRecipe) recipes.getFirst().value()).assemble(input);
        h.assertTrue(block.is(EdenBlocks.GRAVILITE_BLOCK.asItem()) && block.getCount() == 1, "Gravilite duplication");
        var unpack = CraftingInput.of(1,1,List.of(block));
        var recipe = world.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, unpack, world).orElseThrow();
        var result = recipe.value().assemble(unpack);
        h.assertTrue(result.is(shard.getItem()) && result.getCount() == 4, "Unpacking gravilite");
        h.succeed();
    }

    public static void paintings(GameTestHelper h) {
        var world = h.getLevel();
        var paintings = paulevs.edenring.paintings.EdenPaintings.getPaintings();
        h.assertTrue(paintings.size() == 10, "Painting count " + paintings.size());
        for (int x=1;x<8;x++) for (int y=1;y<8;y++) h.setBlock(new BlockPos(x,y,3),Blocks.STONE);
        var pos = h.absolutePos(new BlockPos(4,4,4));
        for (var info : paintings) {
            var art = new paulevs.edenring.entities.EdenPainting(world,pos,Direction.SOUTH,info);
            h.assertTrue(art.survives(), "Cannot hang " + info.getId());
            h.assertTrue(art.getBoundingBox().getXsize() == info.getWidth()/16.0
                    && art.getBoundingBox().getYsize() == info.getHeight()/16.0, "Invalid bounds " + art.getBoundingBox());
            var tag = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, world.registryAccess());
            art.saveWithoutId(tag);
            var copy = EdenEntities.LIMPHIUM_PAINTING.create(world, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            copy.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, world.registryAccess(), tag.buildResult()));
            h.assertTrue(copy.getPainting() == info && copy.getDirection() == Direction.SOUTH, "Painting save " + info.getId());
        }
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        player.setItemInHand(hand,EdenItems.LIMPHIUM_PAINTING.getDefaultInstance());
        var hit = new BlockHitResult(Vec3.atCenterOf(pos.north()),Direction.SOUTH,pos.north(),false);
        player.getItemInHand(hand).useOn(new UseOnContext(player,hand,hit));
        h.assertTrue(player.getItemInHand(hand).isEmpty(), "Painting placement failed");
        h.assertEntityPresent(EdenEntities.LIMPHIUM_PAINTING);
        h.succeed();
    }

    public static void growAquatus(GameTestHelper h) {
        grow(h,EdenBlocks.AQUATUS_SAPLING,Blocks.SAND);
    }

    public static void growAuritis(GameTestHelper h) {
        grow(h,EdenBlocks.AURITIS_SAPLING,EdenBlocks.EDEN_GRASS_BLOCK);
    }

    public static void growPulse(GameTestHelper h) {
        grow(h,EdenBlocks.PULSE_TREE_SAPLING,EdenBlocks.EDEN_GRASS_BLOCK);
    }

    private static Map<Block,Integer> blockCounts(net.minecraft.world.level.chunk.ChunkAccess chunk) {
        var counts = new HashMap<Block,Integer>();
        for (var section : chunk.getSections()) {
            section.getStates().count((state,count) -> {
                if (count > 0) counts.merge(state.getBlock(), count, Integer::sum);
            });
        }
        return counts;
    }

    private static void grow(GameTestHelper h, Block sapling, Block soil) {
        for (int x=0;x<9;x++) for(int z=0;z<9;z++) h.setBlock(new BlockPos(x,1,z),soil);
        var pos = new BlockPos(4,2,4);
        h.setBlock(pos,sapling);
        var random = net.minecraft.util.RandomSource.create(123);
        for (int i=0;i<12 && h.getBlockState(pos).is(sapling);i++)
            ((net.minecraft.world.level.block.BonemealableBlock)sapling).performBonemeal(h.getLevel(),random,h.absolutePos(pos),h.getBlockState(pos),net.minecraft.world.level.block.BonemealSource.INTERACTION);
        h.assertTrue(!h.getBlockState(pos).is(sapling) && !h.getBlockState(pos.above()).isAir(), "No growth " + sapling);
        h.succeed();
    }

    public static void growBalloon(GameTestHelper h) {
        grow(h, EdenBlocks.BALLOON_MUSHROOM_SMALL, EdenBlocks.EDEN_MYCELIUM);
    }

    public static void mushroomHarvest(GameTestHelper h) {
        var top = EdenBlocks.TALL_BALLOON_MUSHROOM.defaultBlockState();
        var pos = h.absolutePos(new BlockPos(4,3,4));
        var world = h.getLevel();
        var small = EdenBlocks.BALLOON_MUSHROOM_SMALL.defaultBlockState();
        world.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        h.assertTrue(!small.canSurvive(world,pos), "Balloon mushroom on stone");
        world.setBlockAndUpdate(pos.below(), EdenBlocks.EDEN_MYCELIUM.defaultBlockState());
        h.assertTrue(small.canSurvive(world,pos), "Balloon mushroom on mycelium");
        for (int i=0;i<4;i++) {
            var part = top.setValue(paulevs.edenring.blocks.TallBalloonMushroom.TEXTURE,i);
            var sheared = Block.getDrops(part,world,pos,null,null,Items.SHEARS.getDefaultInstance());
            h.assertTrue(sheared.size()==1 && sheared.getFirst().is(top.getBlock().asItem()), "Shearing part " + i);
            var drops = Block.getDrops(part,world,pos,null,null,ItemStack.EMPTY);
            if (i==3) {
                h.assertTrue(drops.size()==1 && drops.getFirst().is(small.getBlock().asItem())
                        && drops.getFirst().getCount() >= 1 && drops.getFirst().getCount() <= 3, "Missing cap loot " + drops);
            } else {
                h.assertTrue(drops.isEmpty() || (drops.size()==1 && drops.getFirst().is(Items.STICK)
                        && drops.getFirst().getCount() <= 2), "Unexpected stem loot " + drops);
            }
        }
        h.succeed();
    }

    public static void plantDrops(GameTestHelper h) {
        var pos = h.absolutePos(new BlockPos(3,3,3));
        for (var block : List.of(EdenBlocks.VOLVOX_BLOCK, EdenBlocks.VOLVOX_BLOCK_DENSE,
                EdenBlocks.IRON_GRASS, EdenBlocks.COPPER_GRASS, EdenBlocks.GOLD_GRASS)) {
            var loot = Block.getDrops(block.defaultBlockState(),h.getLevel(),pos,null,null,Items.SHEARS.getDefaultInstance());
            h.assertTrue(loot.size()==1 && loot.getFirst().is(block.asItem()) && loot.getFirst().getCount()==1,
                    "Unexpected loot from " + block + " " + loot);
        }
        h.succeed();
    }

    public static void coloredBlocks(GameTestHelper h) {
        var seen = new HashSet<Block>();
        var pos = new BlockPos(4,3,4);
        for (var dye : DyeColor.values()) {
            var lantern = EdenBlocks.MYCOTIC_LANTERN_COLORED.get(dye);
            var cap = EdenBlocks.BALLOON_MUSHROOM_SPOROCARP_COLORED.get(dye);
            for (var block : List.of(lantern,cap)) {
                h.assertTrue(seen.add(block) && block.asItem()!=Items.AIR,"Missing color " + dye);
                h.setBlock(pos,block);
                h.assertBlockPresent(block,pos);
                if (block==lantern) h.assertTrue(h.getBlockState(pos).getLightEmission()==15,"Dark lantern " + dye);
            }
        }
        h.assertTrue(seen.size()==32,"Color count");
        h.assertTrue(EdenBlocks.SYMBIOTIC_MOLD.defaultBlockState().getLightEmission()==0
                && EdenBlocks.SYMBIOTIC_MOLD_EMISSIVE.defaultBlockState().getLightEmission()==13,"Mold lighting");
        h.succeed();
    }

    public static void tools(GameTestHelper h) {
        for (var entry : Map.of(EdenItems.ASTRALLIUM_PICKAXE,Blocks.ANCIENT_DEBRIS,
                EdenItems.ASTRALLIUM_SHOVEL,Blocks.DIRT, EdenItems.ASTRALLIUM_AXE,Blocks.OAK_LOG,
                EdenItems.ASTRALLIUM_HOE,Blocks.HAY_BLOCK).entrySet()) {
            var stack = entry.getKey().getDefaultInstance();
            var state = entry.getValue().defaultBlockState();
            h.assertTrue(stack.getDestroySpeed(state)==9F, "Mining speed " + stack + " " + stack.getDestroySpeed(state));
            var pos = new BlockPos(4,2,4);
            var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,stack);
            h.setBlock(pos,state);
            stack.mineBlock(h.getLevel(),state,h.absolutePos(pos),player);
            h.assertTrue(stack.getDamageValue()==1,"No wear " + stack);
        }
        h.succeed();
    }

    public static void weapon(GameTestHelper h) {
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var target = h.spawn(net.minecraft.world.entity.EntityTypes.COW,new BlockPos(4,2,4));
        var sword = EdenItems.ASTRALLIUM_SWORD.getDefaultInstance();
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,sword);
        player.tick();
        var hp = target.getHealth();
        player.attack(target);
        h.assertTrue(target.getHealth()<hp && sword.getDamageValue()==1, "Sword failed " + target.getHealth() + " " + sword.getDamageValue());
        h.succeed();
    }

    public static void diskwingVariants(GameTestHelper h) {
        var world = h.getLevel();
        var mob = h.spawn(EdenEntities.DISKWING,new BlockPos(3,4,3));
        h.assertTrue(mob.isNoGravity() && !mob.isFood(Items.WHEAT.getDefaultInstance()),"Diskwing behavior");
        for (var variant : paulevs.edenring.entities.DiskwingEntity.DiskwingType.VALUES) {
            mob.setVariant(variant);
            for (int size : new int[]{0,128,255}) {
                mob.setScale(size);
                var tag = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, world.registryAccess());
                mob.saveWithoutId(tag);
                var copy = EdenEntities.DISKWING.create(world, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                copy.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, world.registryAccess(), tag.buildResult()));
                h.assertTrue(copy.getVariant()==variant && Math.abs(copy.getDiskwingScale()-(0.75F+size/1020F))<0.0001F,
                        "Diskwing save " + variant + " size " + size);
            }
        }
        var worm = h.spawn(EdenEntities.LIL_WORM,new BlockPos(4,4,4));
        for (var entity : List.of(mob,worm)) {
            var health = entity.getHealth();
            h.assertTrue(!entity.causeFallDamage(40F,1F,entity.damageSources().fall()) && entity.getHealth()==health,
                    "Unexpected fall damage " + entity);
        }
        h.succeed();
    }

    public static void lightning(GameTestHelper h) {
        var ray = h.spawn(EdenEntities.LIGHTNING_RAY,new BlockPos(4,4,4));
        var offset = new Vec3(1,-2,3);
        ray.setEnd(ray.position().add(offset));
        h.assertTrue(ray.getDir().equals(offset),"Wrong ray direction");
        h.runAfterDelay(3, () -> h.assertTrue(ray.isAlive(),"Ray vanished early"));
        h.runAfterDelay(10, () -> {
            h.assertTrue(ray.isRemoved(),"Ray never despawned");
            h.succeed();
        });
    }

    public static void featureMatrix(GameTestHelper h) {
        var world = h.getLevel();
        var random = net.minecraft.util.RandomSource.create(7241);
        var registry = world.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
        var ids = registry.keySet().stream().filter(key -> key.getNamespace().equals("edenring")).toList();
        h.assertTrue(ids.size()==52, "Placement registry " + ids);
        // Keep terrain generation clear of the other templates and the structure roof.
        var origin = h.absolutePos(new BlockPos(4,4,4));
        int invoked=0;
        var declined = new ArrayList<String>();
        for (var field : EdenFeatures.class.getFields()) {
            if (field.getType()!=org.betterx.wover.feature.api.placed.BoundPlacedFeatureKey.class) continue;
            var name = field.getName();
            var center = new BlockPos((origin.getX() & ~15) + 72 + (invoked%8)*32, 96, (origin.getZ() & ~15) + 72 + (invoked/8)*32);
            boolean floating = name.equals("SMALL_ISLAND") || name.startsWith("GRAVILITE_");
            var soil = switch (name) {
                case "AZALEA_RARE", "FLOWERING_AZALEA_RARE" -> Blocks.MOSS_BLOCK;
                case "AQUATUS", "GRAVEL_FLOOR" -> Blocks.SAND;
                case "BALLOON_MUSHROOM_TREE", "OLD_BALLOON_MUSHROOM_TREE", "TALL_BALLOON_MUSHROOM",
                     "MYCOTIC_GRASS", "TALL_MYCOTIC_GRASS", "BALLOON_MUSHROOM_SMALL" -> EdenBlocks.EDEN_MYCELIUM;
                case "GRASS_FLOOR" -> Blocks.SAND;
                default -> EdenBlocks.EDEN_GRASS_BLOCK;
            };
            for (var p : BlockPos.betweenClosed(center.offset(-4,-1,-4),center.offset(4,4,4))) {
                var block = !floating && p.getY()<center.getY() ? soil : Blocks.AIR;
                if (!world.getBlockState(p).is(block)) world.setBlock(p,block.defaultBlockState(),2);
            }
            boolean rock = name.startsWith("ORE_") || name.startsWith("LAYERED_")
                    || name.equals("SLATE_LAYER") || name.equals("TUFF_LAYER") || name.equals("CALCITE_LAYER");
            var chunk = world.getChunk(center);
            if (rock || name.equals("PARIGNUM")) {
                var cursor = new BlockPos.MutableBlockPos();
                for (int y=8; y<252; y++) {
                    if (!rock && y%4!=0) continue;
                    for (int x=-8;x<8;x++) for (int z=-8;z<8;z++) {
                        cursor.set(center.getX()+x,y,center.getZ()+z);
                        chunk.setBlockState(cursor, Blocks.STONE.defaultBlockState(), 0);
                    }
                }
            } else if (name.equals("SMALL_ISLAND")) {
                for (int y=0;y<96;y++) world.setBlock(new BlockPos(center.getX(),y,center.getZ()),Blocks.AIR.defaultBlockState(),2);
            }
            // These are full server chunks. Recreate the heightmap normally available during decoration.
            net.minecraft.world.level.levelgen.Heightmap.primeHeightmaps(chunk,java.util.EnumSet.of(
                    net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG));
            var before = blockCounts(chunk);
            try {
                var key = (org.betterx.wover.feature.api.placed.BoundPlacedFeatureKey) field.get(null);
                boolean changed = false;
                for (int attempt=0;attempt<6 && !changed;attempt++) {
                    boolean placed = EdenFeatures.placeInWorld(key,world,center,random);
                    changed = placed && !before.equals(blockCounts(chunk));
                }
                if (!changed) declined.add(name);
                invoked++;
            } catch (ReflectiveOperationException e) {
                throw new AssertionError(name,e);
            }
        }
        h.assertTrue(declined.isEmpty(), "Features without block changes " + declined);
        h.assertTrue(invoked==52,"Feature count " + invoked);
        System.out.println("Eden features exercised " + invoked + ", declined this site " + declined);
        h.succeed();
    }

    public static void portalPhysics(GameTestHelper h) {
        var world = h.getLevel();
        var center = h.absolutePos(new BlockPos(4,3,4));
        EdenPortal.buildPortal(world,center);
        for (var pos : List.of(center,center.below().east())) {
            var state = world.getBlockState(pos);
            for (Direction direction : Direction.values())
                h.assertTrue(!net.minecraft.world.level.block.piston.PistonBaseBlock.isPushable(
                        state,world,pos,direction,true,direction), "Piston moved portal " + state + " " + direction);
        }
        var crystal = Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,Direction.UP);
        h.assertTrue(crystal.canSurvive(world,center.east()), "Amethyst support");
        h.succeed();
    }

    public static void itemGravity(GameTestHelper h) {
        var world = h.getLevel();
        var pos = new BlockPos(4,1,4);
        h.setBlock(pos,EdenBlocks.GRAVITY_COMPRESSOR);
        h.setBlock(pos.east(),Blocks.REDSTONE_BLOCK);
        var origin = Vec3.atCenterOf(h.absolutePos(pos.above(2)));
        var item = new net.minecraft.world.entity.item.ItemEntity(world,origin.x,origin.y,origin.z,Items.STICK.getDefaultInstance());
        item.setDeltaMovement(Vec3.ZERO);
        world.addFreshEntity(item);
        h.runAfterDelay(4, () -> {
            h.assertTrue(item.getDeltaMovement().y>0,"Powered compressor didn't lift item");
            h.setBlock(pos.east(),Blocks.AIR);
            item.setDeltaMovement(Vec3.ZERO);
        });
        h.runAfterDelay(8, () -> {
            h.assertTrue(item.getDeltaMovement().y<0,"Item did not fall after power removal");
            item.discard();
            h.succeed();
        });
    }

    public static void grazing(GameTestHelper h) {
        var pos = new BlockPos(4,2,4);
        h.setBlock(pos.below(),EdenBlocks.EDEN_GRASS_BLOCK);
        var sheep = h.spawn(net.minecraft.world.entity.EntityTypes.SHEEP,pos);
        sheep.setNoAi(true);
        var goal = new net.minecraft.world.entity.ai.goal.EatBlockGoal(sheep);
        goal.start();
        for (int i=0;i<42;i++) goal.tick();
        h.assertBlockPresent(Blocks.DIRT,pos.below());
        h.succeed();
    }

    public static void compost(GameTestHelper h) {
        var world = h.getLevel();
        var pos = h.absolutePos(new BlockPos(4,2,4));
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        var compostables = new java.util.LinkedHashMap<net.minecraft.world.item.Item, Float>();
        compostables.put(EdenItems.LIMPHIUM_LEAF,0.3F);
        compostables.put(EdenItems.LIMPHIUM_LEAF_DRYED,0.3F);
        for (var block : EdenBlocks.getModBlocks()) {
            if (block.asItem() == net.minecraft.world.item.Items.AIR) continue;
            if (block instanceof org.betterx.bclib.blocks.BaseLeavesBlock) compostables.put(block.asItem(),0.3F);
            else if (block instanceof net.minecraft.world.level.block.BonemealableBlock
                    && !(block instanceof net.minecraft.world.level.block.GrassBlock)) compostables.put(block.asItem(),0.1F);
        }
        System.out.println("Eden compostables " + compostables);
        for (var item : compostables.keySet()) {
            world.setBlockAndUpdate(pos,Blocks.COMPOSTER.defaultBlockState());
            var stack = item.getDefaultInstance();
            player.setItemInHand(hand,stack);
            world.getBlockState(pos).useItemOn(stack,world,player,hand,
                    new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false));
            h.assertTrue(stack.isEmpty() && world.getBlockState(pos).getValue(net.minecraft.world.level.block.ComposterBlock.LEVEL)==1,
                    "Cannot compost " + item);
        }
        h.succeed();
    }

    public static void mobLoot(GameTestHelper h) {
        var world = h.getLevel();
        var pos = new BlockPos(4,3,4);
        var bounds = new net.minecraft.world.phys.AABB(h.absolutePos(pos)).inflate(2);
        var worm = h.spawn(EdenEntities.LIL_WORM,pos);
        var diskwing = h.spawn(EdenEntities.DISKWING,pos);
        for (var mob : List.of(worm,diskwing)) {
            mob.hurtServer(world,mob.damageSources().generic(),1000F);
            h.assertTrue(mob.isDeadOrDying(),"Expected lethal damage to " + mob);
            h.assertTrue(world.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,bounds).isEmpty(),
                    "Unexpected default loot for " + mob);
        }
        h.succeed();
    }

    public static void wallSlide(GameTestHelper h) {
        var at = new BlockPos(3,5,3);
        var worm = h.spawn(EdenEntities.LIL_WORM,at);
        var center = h.absolutePos(at);
        worm.setPos(center.getX()+0.76, center.getY()+0.4,center.getZ()+0.5);
        worm.setOnGround(false);
        var node = new net.minecraft.world.level.pathfinder.Node(center.getX(),center.getY()-2,center.getZ()+1);
        var path = new net.minecraft.world.level.pathfinder.Path(new ArrayList<>(List.of(node)),center.south().below(2),true);
        h.assertTrue(worm.getNavigation().moveTo(path,0.3),"Missing downhill path");
        try {
            var slide = worm.getClass().getDeclaredMethod("applyWallSlide");
            slide.setAccessible(true);
            worm.setDeltaMovement(0,-0.4,0.1);
            slide.invoke(worm);
            h.assertTrue(worm.getDeltaMovement().y == -0.4,"Slowing without wall");
            h.setBlock(at.east(),Blocks.STONE);
            slide.invoke(worm);
            h.assertTrue(Math.abs(worm.getDeltaMovement().y+0.045)<0.00001,"Missing wall slide");
            worm.setDeltaMovement(0,-0.4,-0.1);
            slide.invoke(worm);
            h.assertTrue(worm.getDeltaMovement().y == -0.4,"Sliding against path direction");
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        h.succeed();
    }
}
