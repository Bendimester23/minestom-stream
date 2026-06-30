package hu.bendi.mapstream;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.GameMode;
import net.minestom.server.event.player.AsyncPlayerConfigurationEvent;
import net.minestom.server.instance.LightingChunk;
import net.minestom.server.instance.block.Block;

public class ServerMain {

    static void main(String... args) {
        MinecraftServer server = MinecraftServer.init();

        var instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.setGenerator(unit -> {
            unit.modifier().fillHeight(0, 5, Block.STONE);
        });
        instance.setChunkSupplier(LightingChunk::new);

        MinecraftServer.getGlobalEventHandler().addListener(AsyncPlayerConfigurationEvent.class, e -> {
            e.setSpawningInstance(instance);
            e.getPlayer().setRespawnPoint(new Pos(0, 10, 0));
            e.getPlayer().setGameMode(GameMode.CREATIVE);
        });

        MinecraftServer.getCommandManager().register(new MapWallCommand(instance));

        server.start("0.0.0.0", 25565);
    }
}
