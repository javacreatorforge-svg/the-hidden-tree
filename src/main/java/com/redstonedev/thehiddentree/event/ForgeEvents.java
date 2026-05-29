package com.redstonedev.thehiddentree.event;

import com.redstonedev.thehiddentree.command.TreeDudeCommand;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.Random;

public class ForgeEvents {

    private static final Random RNG = new Random();
    private int tickCounter = 0;

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        TreeDudeCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.getServer() == null) return;

        // Tick the disguise manager every tick (handles proximity/break detection).
        FakeTreeManager.tick();

        tickCounter++;
        if (tickCounter % 100 != 0) return; // ambient spawn check ~5s
        for (ServerLevel level : event.getServer().getAllLevels()) {
            trySpawn(level);
        }
    }

    private void trySpawn(ServerLevel level) {
        List<? extends ServerPlayer> players = level.players();
        if (players.isEmpty()) return;

        for (ServerPlayer player : players) {
            // Does not spawn in caves - require the player to be at/above the surface.
            if (isPlayerUnderground(level, player)) continue;

            // Spawns a lot day & night, even more raining, even more thundering.
            int chance;
            if (level.isThundering())      chance = 120;  // most frequent
            else if (level.isRaining())    chance = 200;
            else                           chance = 350;  // base day/night rate (already frequent)

            if (RNG.nextInt(chance) != 0) continue;

            FakeTreeManager.placeNearPlayer(level, player);
            return;
        }
    }

    private boolean isPlayerUnderground(ServerLevel level, ServerPlayer player) {
        BlockPos pos = player.blockPosition();
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
        return player.getY() < surface - 6;
    }
}
