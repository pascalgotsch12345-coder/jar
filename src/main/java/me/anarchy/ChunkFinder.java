package me.anarchy;

import net.minecraft.block.entity.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.ChunkPos;
import java.util.HashMap;
import java.util.Map;

public class ChunkFinder {
    static final Map<ChunkPos, Integer> found = new HashMap<>(); // chunk -> chests + hoppers
    private static Object world;
    private static int timer;

    static void tick(MinecraftClient mc) {
        found.values().removeIf(v -> v < Settings.chunkMin.value);
        if (timer++ % 40 != 0) return;
        if (world != mc.world) { // new world or dimension
            found.clear();
            world = mc.world;
        }
        ChunkPos me = mc.player.getChunkPos();
        int r = mc.options.getClampedViewDistance();
        for (int x = me.x - r; x <= me.x + r; x++) {
            for (int z = me.z - r; z <= me.z + r; z++) {
                var chunk = mc.world.getChunkManager().getWorldChunk(x, z);
                if (chunk == null) continue;
                int score = 0;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof ChestBlockEntity || be instanceof HopperBlockEntity) score++;
                }
                if (score >= Settings.chunkMin.value) found.put(chunk.getPos(), score);
                else found.remove(chunk.getPos());
            }
        }
    }

    static void clear() { timer = 0; } // finds are remembered
}
