package paulevs.edenring;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import paulevs.edenring.world.EdenPortal;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import java.util.HashSet;
import paulevs.edenring.world.generator.EdenBiomeSource;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="edenring", value=Dist.CLIENT)
public class EdenClientTest {
    private static volatile BlockPos returnPos;
    private static volatile BlockPos surface;
    private static String id;
    private static int stage;
    private static net.minecraft.client.gui.screens.Screen confirmed;
    private static int ticks;

    private static boolean pagingBack;

    private static int checkedSpreads;

    private static void verifySpread(java.io.File directory, int page, int width, int height) {
        try {
            var image = javax.imageio.ImageIO.read(new java.io.File(directory, "screenshots/eden-book-" + page + ".png"));
            double sx = (double) image.getWidth() / width;
            double sy = (double) image.getHeight() / height;
            if (page == 0) {
                int rgb = image.getRGB(image.getWidth()/2, (int)((height/2-70)*sy));
                check((rgb & 255) > (rgb >> 16 & 255) + 35, "Missing blue Eden guide cover");
                return;
            }
            int y = (height - 180) / 2 + 162;
            int left = (width - 300) / 2;
            for (int x : new int[]{left + 24, left + 300 - 24 - 14}) {
                int ink = 0;
                for (int px = (int)(x*sx); px < (x+14)*sx; px++) {
                    for (int py = (int)(y*sy); py < (y+9)*sy; py++) {
                        int rgb = image.getRGB(px,py);
                        if ((rgb >> 16 & 255) < 120 && (rgb >> 8 & 255) < 120 && (rgb & 255) < 120) ink++;
                    }
                }
                check(ink >= 5, "Missing page number on spread " + page + " at " + x);
            }
            checkedSpreads++;
        } catch (java.io.IOException error) {
            throw new AssertionError(error);
        }
    }

    private static boolean turnGuide(paulevs.edenring.gui.GuideBookScreen screen) {
        try {
            var type = screen.getClass();
            var index = type.getDeclaredField("pageIndex");
            var book = type.getDeclaredField("book");
            index.setAccessible(true);
            book.setAccessible(true);
            var contents = book.get(screen);
            var pages = contents.getClass().getDeclaredField("pages");
            pages.setAccessible(true);
            int count = java.lang.reflect.Array.getLength(pages.get(contents)) - 1;
            check(count > 1, "Empty guide");
            int current = index.getInt(null);
            if (!pagingBack) {
                var game = net.minecraft.client.Minecraft.getInstance();
                int width = screen.width, height = screen.height;
                net.minecraft.client.Screenshot.grab(game.gameDirectory, "eden-book-" + current + ".png", game.gameRenderer.mainRenderTarget(), 1,
                        message -> game.execute(() -> {
                            verifySpread(game.gameDirectory, current, width, height);
                        }));
            }
            if (current + 1 >= count) pagingBack = true;
            if (pagingBack && current == 0) {
                System.out.println("Eden guide pages visited " + count);
                return true;
            }
            var field = type.getDeclaredField(pagingBack ? "arrowBack" : "arrowNext");
            field.setAccessible(true);
            var arrow = (java.awt.Point)field.get(screen);
            check(arrow.x != 0 || arrow.y != 0, "Missing navigation arrow");
            screen.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(arrow.x+8,arrow.y+8,
                    new net.minecraft.client.input.MouseButtonInfo(0,0)),false);
            int expected = pagingBack ? Math.max(0,current-2) : (current==0 ? 1 : current+2);
            check(index.getInt(null)==expected, "Guide navigation from " + current);
            return false;
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static void check(boolean valid, String message) {
        if (!valid) throw new AssertionError(message);
    }

    private static void verifyGeneration(net.minecraft.server.level.ServerLevel level) {
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        check(source instanceof EdenBiomeSource, "Unexpected biome source");
        var resolver = source.createUncachedResolver(level.getChunkSource().randomState());
        var seen = new HashSet<String>();
        for (int x = -384; x <= 384; x += 32) {
            for (int z = -384; z <= 384; z += 32) {
                for (int y = 0; y < 64; y += 4) {
                    seen.add(resolver.getNoiseBiome(x,y,z).unwrapKey().orElseThrow().identifier().toString());
                }
            }
        }
        System.out.println("Eden biomes sampled " + seen);
        check(seen.size() == 13, "Unexpected distribution " + seen);
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("edenring.clientTest")) return;
        var game = Minecraft.getInstance();
        if (stage == 0 && game.gui.screen() instanceof net.neoforged.neoforge.client.gui.LoadingErrorScreen screen) {
            var proceed = net.neoforged.fml.i18n.FMLTranslations.parseMessage("fml.button.continue.launch");
            screen.children().stream().filter(net.minecraft.client.gui.components.Button.class::isInstance)
                    .map(net.minecraft.client.gui.components.Button.class::cast)
                    .filter(button -> button.getMessage().getString().equals(proceed)).findFirst()
                    .orElseThrow(() -> new AssertionError("Fatal NeoForge loading error"))
                    .onPress(new net.minecraft.client.input.KeyEvent(257,0,0,false));
            return;
        }
        if (stage == 0 && game.gui.screen() instanceof org.betterx.wover.ui.impl.client.WelcomeScreen) game.gui.screen().onClose();
        if (stage == 13 && game.gui.screen() instanceof org.betterx.bclib.client.gui.screens.ConfirmFixScreen screen && confirmed != screen) {
            confirmed = screen;
            // Accept both default options on BCLib's migration prompt for the test save.
            try {
                var confirm = screen.getClass().getDeclaredMethod("resolve", boolean.class, boolean.class);
                confirm.setAccessible(true);
                confirm.invoke(screen, true, true);
            } catch (ReflectiveOperationException e) {
                throw new AssertionError("BCLib migration prompt", e);
            }
            return;
        }
        if (stage == 13 && game.gui.screen() instanceof net.minecraft.client.gui.screens.BackupConfirmScreen screen && confirmed != screen) {
            confirmed = screen;
            var skip = net.minecraft.network.chat.Component.translatable("selectWorld.backupJoinSkipButton").getString();
            screen.children().stream().filter(net.minecraft.client.gui.components.Button.class::isInstance)
                    .map(net.minecraft.client.gui.components.Button.class::cast)
                    .filter(button -> button.getMessage().getString().equals(skip)).findFirst().orElseThrow().onPress(new net.minecraft.client.input.KeyEvent(257,0,0,false));
            return;
        }
        if (++ticks > 3600) throw new AssertionError("Timed out in stage " + stage + " screen " + game.gui.screen());
        if (stage == 0 && game.isGameLoadFinished() && game.gui.screen() instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen) {
            game.gui.setScreen(new TitleScreen());
        }
        if (System.getProperty("edenring.network") != null) {
            if (game.level != null && game.player != null && game.getSingleplayerServer()==null && game.gui.screen() == null) {
                if (stage == 0 && game.level.dimension().equals(EdenRing.EDEN_RING_KEY)) {
                    check(net.neoforged.fml.ModList.get().isLoaded("jade") && net.neoforged.fml.ModList.get().isLoaded("jei"), "Missing integrations");
                    try {
                        java.nio.file.Files.createFile(java.nio.file.Path.of(System.getProperty("edenring.network"),"arrived"));
                    } catch (java.io.IOException e) { throw new AssertionError(e); }
                    System.out.println("Eden remote dimension loaded");
                    stage++;
                    ticks = 0;
                } else if (stage == 1 && game.level.dimension().equals(Level.OVERWORLD) && game.player.blockPosition().equals(new BlockPos(0,200,0))) {
                    stage++;
                    ticks = 0;
                } else if (stage == 2 && ticks > 60) {
                    check(game.level.dimension().equals(Level.OVERWORLD),"Multiplayer portal bounce");
                    System.out.println("Eden multiplayer client passed");
                    game.stop();
                    stage++;
                }
            }
            return;
        }
        if (stage == 0 && game.isGameLoadFinished() && game.gui.screen() instanceof TitleScreen && game.gui.overlay() == null) {
            stage++;
            if (Boolean.getBoolean("edenring.verifyJar")) {
                var origin = EdenRing.class.getProtectionDomain().getCodeSource().getLocation().toString();
                System.out.println("Eden client code source " + origin);
                check(origin.contains(".jar"), "Client did not load jar " + origin);
            for (var variant : paulevs.edenring.entities.DiskwingEntity.DiskwingType.VALUES) {
                for (var image : java.util.List.of(variant.getTexture(),variant.getGlow()))
                    check(game.getResourceManager().getResource(image).isPresent(), "Missing Diskwing " + image);
            }
            }
            for (var painting : paulevs.edenring.paintings.EdenPaintings.getPaintings())
                check(game.getResourceManager().getResource(painting.getTexture()).isPresent(), "Missing painting " + painting.getTexture());
            game.options.pauseOnLostFocus = false;
            game.options.renderDistance().set(5);
            game.options.simulationDistance().set(5);
            id = "eden-test-" + System.currentTimeMillis();
            var settings = new LevelSettings(id, GameType.CREATIVE, LevelSettings.DifficultySettings.DEFAULT, true, WorldDataConfiguration.DEFAULT);
            game.createWorldOpenFlows().createFreshLevel(id, settings, new WorldOptions(1, false, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(),
                new TitleScreen());
        } else if (stage == 1 && game.player != null && game.gui.screen() == null) {
            var models = game.getModelManager();
            for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
                if (!key.getNamespace().equals("edenring")) continue;
                var state = new net.minecraft.client.renderer.item.ItemStackRenderState();
                game.getItemModelResolver().updateForTopItem(state, item.getDefaultInstance(),
                        net.minecraft.world.item.ItemDisplayContext.GUI, null, null, 0);
                var sprite = state.pickParticleMaterial(net.minecraft.util.RandomSource.create(1));
                check(!state.isEmpty() && sprite != null && !sprite.sprite().contents().name().equals(MissingTextureAtlasSprite.getLocation()), "Broken item " + key);
            }
            for (var block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
                if (!net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals("edenring")) continue;
                for (var state : block.getStateDefinition().getPossibleStates()) {
                    if (state.getRenderShape() != net.minecraft.world.level.block.RenderShape.MODEL) continue;
                    var model = models.getBlockStateModelSet().get(state);
                    for (int i = -1; i < 6; i++) {
                        var side = i < 0 ? null : net.minecraft.core.Direction.from3DDataValue(i);
                        check(model != models.getBlockStateModelSet().missingModel(), "Missing " + state);
                        var parts = new java.util.ArrayList<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart>();
                        model.collectParts(net.minecraft.util.RandomSource.create(1), parts);
                        for (var part : parts)
                        for (var quad : part.getQuads(side)) {
                            check(!quad.materialInfo().sprite().contents().name().equals(MissingTextureAtlasSprite.getLocation()), "Broken block " + state);
                        }
                    }
                }
            }
            stage++;
            var server = game.getSingleplayerServer();
            server.execute(() -> {
                var eden = server.getLevel(EdenRing.EDEN_RING_KEY);
                if (eden == null) throw new AssertionError("Missing Eden Ring " + server.levelKeys());
                verifyGeneration(eden);
                var player = server.getPlayerList().getPlayers().getFirst();
                player.setGameMode(GameType.CREATIVE);
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
                for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                    var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
                    if (key.getNamespace().equals("edenring") && key.getPath().startsWith("astrallium_")
                            && item.getDefaultInstance().has(net.minecraft.core.component.DataComponents.EQUIPPABLE))
                        player.setItemSlot(item.getDefaultInstance().get(net.minecraft.core.component.DataComponents.EQUIPPABLE).slot(), item.getDefaultInstance());
                }
                var wall = new BlockPos(0,201,6);
                for (int x=-3;x<=3;x++) for (int y=-1;y<4;y++)
                    server.overworld().setBlockAndUpdate(wall.offset(x,y,0), net.minecraft.world.level.block.Blocks.QUARTZ_BLOCK.defaultBlockState());
                var art = new paulevs.edenring.entities.EdenPainting(server.overworld(), wall.north(), net.minecraft.core.Direction.NORTH,
                        paulevs.edenring.paintings.EdenPaintings.getPainting(5));
                check(art.getPainting().getRawID() == 5, "Server painting variant");
                check(art.survives() && server.overworld().addFreshEntity(art), "Painting placement");
                var entrance = new BlockPos(0, 200, 0);
                EdenPortal.buildPortal(server.overworld(), entrance);
                player.teleportTo(server.overworld(), 0.5, 200, 0.5, java.util.Set.of(), 0, 0, false);
            });
        } else if (stage == 2 && game.level != null && game.level.dimension().equals(EdenRing.EDEN_RING_KEY)
                && game.gui.screen() == null && game.level.getChunkSource().getLoadedChunksCount() > 25) {
            stage++;
            var server = game.getSingleplayerServer();
            server.execute(() -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                var exit = player.blockPosition();
                check(EdenPortal.checkOldPortal(player.level(), exit), "Missing return portal " + exit);
                returnPos = exit;
                var world = player.level();
                float sun = world.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.SUN_ANGLE, player.position()) / 360.0F;
                boolean night = sun > 0.25F && sun < 0.75F;
                var allay = net.minecraft.world.entity.EntityTypes.ALLAY;
                var vex = net.minecraft.world.entity.EntityTypes.VEX;
                var source = (night ? allay : vex).create(world, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                var target = night ? vex : allay;
                source.setPos(player.getX(), player.getY()+3, player.getZ());
                source.setNoAi(true);
                check(world.addFreshEntity(source), "Cannot spawn conversion mob");
                var box = source.getBoundingBox().inflate(1);
                source.tick();
                var converted = world.getEntities(source, box, mob -> mob.getType() == target);
                check(source.isRemoved() && converted.size() == 1, "Eden conversion failed at sun angle " + sun);
                converted.getFirst().discard();
                System.out.println("Eden conversion passed " + target);
                int oreBlocks = 0;
                for (int cx=-4; cx<=4; cx++) for (int cz=-4; cz<=4; cz++) {
                    for (var section : world.getChunk(cx,cz).getSections())
                        if (section.maybeHas(state -> state.is(paulevs.edenring.registries.EdenBlocks.ASTRALLIUM_ORE))) {
                            var found = new java.util.concurrent.atomic.AtomicInteger();
                            section.getStates().count((state, count) -> {
                                if (state.is(paulevs.edenring.registries.EdenBlocks.ASTRALLIUM_ORE)) found.addAndGet(count);
                            });
                            oreBlocks += found.get();
                        }
                }
                System.out.println("Natural Astrallium blocks " + oreBlocks);
                check(oreBlocks > 0, "No natural Astrallium");
                int top = 0;
                BlockPos island = null;
                for (int x = -48; x <= 48; x += 4) {
                    for (int z = -48; z <= 48; z += 4) {
                        int height = world.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE,x,z);
                        if (height > top && x*x + z*z > 100) {
                            top = height;
                            island = new BlockPos(x,top-1,z);
                        }
                    }
                }
                check(island != null && !world.isEmptyBlock(island), "No islands in generated chunks");
                System.out.println("Eden surface " + island + " " + world.getBlockState(island));
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
                player.teleportTo(world, island.getX(), top+12, island.getZ()-18, java.util.Set.of(), 0, 0, false);
                surface = island;
            });
            game.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
            game.player.setXRot(0);
            if (game.gui.hud.isHidden() != true) game.gui.hud.toggle();
            ticks = 0;
        } else if (stage == 3 && ticks > 120 && surface != null && !game.level.isEmptyBlock(surface)) {
            for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) {
                if (slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR) {
                    var item = game.player.getItemBySlot(slot).getItem();
                    check(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item).getPath().startsWith("astrallium_"),
                            "Armor missing on client " + slot);
                }
            }
            stage++;
            net.minecraft.client.Screenshot.grab(game.gameDirectory, "eden-armor.png", game.gameRenderer.mainRenderTarget(), 1,
                message -> game.execute(() -> {
                    game.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                    game.player.setYRot(0);
                    game.player.setXRot(38);
                    ticks = 0;
                    stage++;
                }));
        } else if (stage == 5 && ticks > 40) {
            stage++;
            net.minecraft.client.Screenshot.grab(game.gameDirectory, "eden-world.png", game.gameRenderer.mainRenderTarget(), 1,
                message -> game.execute(() -> {
                    var server = game.getSingleplayerServer();
                    server.execute(() -> server.getPlayerList().getPlayers().getFirst().teleportTo(
                            returnPos.getX()+0.5, returnPos.getY()+5, returnPos.getZ()-6));
                    game.player.setXRot(32);
                    ticks = 0;
                    stage = 20;
                }));
        } else if (stage == 20 && ticks > 60) {
            stage = 21;
            net.minecraft.client.Screenshot.grab(game.gameDirectory, "eden-portal.png", game.gameRenderer.mainRenderTarget(), 1,
                message -> game.execute(() -> { var server = game.getSingleplayerServer();
                    server.execute(() -> server.getPlayerList().getPlayers().getFirst().teleportTo(
                            returnPos.getX()+0.5, returnPos.getY(), returnPos.getZ()+0.5));
                    stage = 7; }));
        } else if (stage == 7 && game.level != null && game.level.dimension().equals(Level.OVERWORLD)
                && game.gui.screen() == null && game.player.blockPosition().equals(new BlockPos(0, 200, 0))) {
            stage++;
            System.out.println("Eden round trip passed");
            game.player.setXRot(0);
            game.player.setYRot(0);
            ticks = 0;
        } else if (stage == 8 && ticks > 60) {
            check(game.level.dimension().equals(Level.OVERWORLD), "Returned player bounced back through portal");
            var art = game.level.getEntitiesOfClass(paulevs.edenring.entities.EdenPainting.class, new net.minecraft.world.phys.AABB(new BlockPos(0,201,5)).inflate(2));
            if (art.isEmpty() && ticks < 400) return;
            check(art.size() == 1 && art.getFirst().getPainting().getRawID() == 5, "Painting sync " + art.stream().map(a -> a.getPainting().getRawID()).toList());
            stage++;
            net.minecraft.client.Screenshot.grab(game.gameDirectory, "eden-painting.png", game.gameRenderer.mainRenderTarget(), 1,
                    message -> game.execute(() -> stage++));
        } else if (stage == 10) {
            stage++;
            if (game.gui.hud.isHidden() != false) game.gui.hud.toggle();
            game.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                    paulevs.edenring.registries.EdenItems.GUIDE_BOOK.getDefaultInstance());
            game.player.getMainHandItem().use(game.level, game.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            ticks = 0;
        } else if (stage == 11 && ticks > 10) {
            check(game.gui.screen() instanceof paulevs.edenring.gui.GuideBookScreen, "Guide did not open");
            if (ticks % 5 != 0 || !turnGuide((paulevs.edenring.gui.GuideBookScreen)game.gui.screen())) return;
            game.gui.screen().onClose();
            stage++;
            var server = game.getSingleplayerServer();
            server.execute(() -> {
                var player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(server.overworld(), 0.5, 201, 4.5, java.util.Set.of(), 0, 0, false);
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
            });
            ticks = 0;
        } else if (stage == 12 && ticks > 20 && game.level.dimension().equals(Level.OVERWORLD)) {
            game.level.disconnect(net.minecraft.client.multiplayer.ClientLevel.DEFAULT_QUIT_MESSAGE);
            game.disconnect(new TitleScreen(), false);
            ticks = 0;
            stage = 22;
        } else if (stage == 22 && game.gui.screen() instanceof TitleScreen && ticks > 20) {
            stage = 13;
            game.createWorldOpenFlows().openWorld(id, () -> { throw new AssertionError("Cannot reopen " + id); });
            ticks = 0;
        } else if (stage == 13 && game.player != null && game.gui.screen() == null && ticks > 80) {
            var art = game.level.getEntitiesOfClass(paulevs.edenring.entities.EdenPainting.class, new net.minecraft.world.phys.AABB(new BlockPos(0,201,5)).inflate(2));
            if (art.isEmpty() && ticks < 400) return;
            check(art.size() == 1 && art.getFirst().getPainting().getRawID() == 5, "Painting after reload " + art);
            stage++;
            var server = game.getSingleplayerServer();
            server.execute(() -> {
                var eden = server.getLevel(EdenRing.EDEN_RING_KEY);
                verifyGeneration(eden);
                check(EdenPortal.checkOldPortal(eden, returnPos), "Return portal lost after reload");
                game.execute(() -> stage++);
            });
        } else if (stage == 15) {
            stage++;
            System.out.println("Eden world reload passed");
            check(checkedSpreads == 17, "Guide renders checked: " + checkedSpreads);
            System.out.println("Eden client tests passed");
            game.level.disconnect(net.minecraft.client.multiplayer.ClientLevel.DEFAULT_QUIT_MESSAGE);
            game.disconnect(new TitleScreen(), false);
            game.stop();
        }
    }
}
