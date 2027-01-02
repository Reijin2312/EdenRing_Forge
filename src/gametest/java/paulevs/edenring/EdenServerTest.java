package paulevs.edenring;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import paulevs.edenring.world.EdenPortal;
import java.nio.file.*;

@EventBusSubscriber(modid="edenring")
public final class EdenServerTest {
    private static int stage, ticks;
    private static BlockPos exit;

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        String dir = System.getProperty("edenring.network");
        if (dir == null || !event.getServer().isDedicatedServer()) return;
        var server = event.getServer();
        if (Files.exists(Path.of(dir,"stop")) || ++ticks > 4800) {
            server.halt(false);
            return;
        }
        var players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) return;
        var player = players.getFirst();
        if (stage == 0) {
            var origin = EdenRing.class.getProtectionDomain().getCodeSource().getLocation();
            if (!origin.toString().contains(".jar")) throw new AssertionError(origin);
            System.out.println("Eden dedicated server JAR " + origin);
            player.setGameMode(GameType.CREATIVE);
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            EdenPortal.buildPortal(server.overworld(),new BlockPos(0,200,0));
            player.teleportTo(server.overworld(),0.5,200,0.5,java.util.Set.of(),0,0,false);
            stage++;
        } else if (stage == 1 && player.level().dimension().equals(EdenRing.EDEN_RING_KEY)) {
            exit = player.blockPosition();
            if (!EdenPortal.checkOldPortal(player.level(),exit)) throw new AssertionError("Missing exit");
            ticks = 0;
            stage++;
        } else if (stage == 2 && ticks > 60 && Files.exists(Path.of(dir,"arrived"))) {
            if (!player.level().dimension().equals(EdenRing.EDEN_RING_KEY)) throw new AssertionError("Portal bounce");
            player.teleportTo(exit.getX()+0.5,exit.getY()+4,exit.getZ()+0.5);
            ticks = 0;
            stage++;
        } else if (stage == 3 && ticks > 50) {
            player.teleportTo(exit.getX()+0.5,exit.getY(),exit.getZ()+0.5);
            stage++;
        } else if (stage == 4 && player.level().dimension().equals(Level.OVERWORLD)) {
            if (!player.blockPosition().equals(new BlockPos(0,200,0))) throw new AssertionError("Invalid return");
            System.out.println("Eden dedicated round trip passed");
            stage++;
        }
    }
}
