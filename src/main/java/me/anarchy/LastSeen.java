package me.anarchy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class LastSeen {
    record Spot(Vec3d pos, long time) {}
    private static final Map<String, Spot> seen = new HashMap<>();
    private static Object world;

    static void tick(MinecraftClient mc) {
        if (world != mc.world) { seen.clear(); world = mc.world; }
        for (var p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            String name = p.getName().getString();
            if (p.getY() < Settings.playerY.value) seen.put(name, new Spot(p.getEntityPos(), System.currentTimeMillis()));
            else seen.remove(name); // came back up
        }
        seen.values().removeIf(s -> System.currentTimeMillis() - s.time() > 300_000); // 5 min
    }

    /** Players who were below the set height and are no longer visible. */
    static Map<String, Spot> lost(MinecraftClient mc) {
        var visible = mc.world.getPlayers().stream()
                .map(p -> p.getName().getString()).collect(Collectors.toSet());
        return seen.entrySet().stream().filter(e -> !visible.contains(e.getKey()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
