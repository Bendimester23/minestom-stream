package hu.bendi.mapstream;

import net.minestom.server.MinecraftServer;
import net.minestom.server.command.builder.Command;
import net.minestom.server.command.builder.arguments.ArgumentGroup;
import net.minestom.server.command.builder.arguments.ArgumentLiteral;
import net.minestom.server.command.builder.arguments.number.ArgumentInteger;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.map.framebuffers.LargeGraphics2DFramebuffer;
import net.minestom.server.network.packet.server.play.MapDataPacket;
import net.minestom.server.timer.TaskSchedule;

import java.awt.*;
import java.util.List;

public class MapWallCommand extends Command {
    InstanceContainer world;

    RenderThread renderThread = new RenderThread();

    public MapWallCommand(InstanceContainer world) {
        super("wall");
        this.world = world;

        super.addSyntax((sender, context) -> {
           if (sender instanceof Player p) {
               for (int x = 0; x < Constants.MAP_COLUMNS; x++) {
                   for (int y = 0; y < Constants.MAP_ROWS; y++) {
                       world.setBlock(x, y+5, -10, Block.OAK_PLANKS);
                       var entity = new MapOnWallEntity(x*Constants.MAP_ROWS+y);
                       entity.setInstance(world, new Pos(x, y+5, -9));
                   }
               }
           }
        });

        super.addSyntax((sender, context) -> {
            sender.sendMessage("asd");
            if (sender instanceof Player p) {
                MinecraftServer.getSchedulerManager().scheduleTask(this::render, TaskSchedule.immediate(), TaskSchedule.tick(1));
                renderThread.startReadback();
            }
        }, new ArgumentLiteral("draw"));

        new Thread(renderThread).start();
    }

    int pos = 0;

    private void render() {
        var data = renderThread.getPixelBuf();


        for (int x = 0; x < Constants.MAP_COLUMNS; x++) {
            for (int y = 0; y < Constants.MAP_ROWS; y++) {
                var tempBuf = new byte[128*128];
                for (int xx = 0; xx < 128; xx++) {
                    for (int yy = 0; yy < 128; yy++) {
                        tempBuf[xx+yy*128] = data[(x*128)+xx+Constants.WIN_WIDTH*(Constants.WIN_HEIGHT - 1 - ((Constants.MAP_ROWS - 1 - y)*128+yy))];
                    }
                }
                var pk = new MapDataPacket(x*Constants.MAP_ROWS+y, (byte) 0, false, false, List.of(), new MapDataPacket.ColorContent((byte) 128, (byte) 128, (byte) 0, (byte) 0, tempBuf));
                world.sendGroupedPacket(pk);
            }
        }
    }
}
