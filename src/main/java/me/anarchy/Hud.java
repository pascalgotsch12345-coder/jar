package me.anarchy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Hud {
    static void render(DrawContext ctx) {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        var font = mc.textRenderer;

        ctx.drawTextWithShadow(font, "ANARCHY CLIENT", 4, 4, 0xFFCC66FF);

        // active modules on the right, longest name first
        List<String> names = new ArrayList<>();
        for (var m : AnarchyClient.Module.values()) if (m.on) names.add(m.label.toUpperCase());
        if (Swing.percent != 100) names.add("SWING SPEED " + Swing.percent + "%");
        names.sort(Comparator.comparingInt((String s) -> font.getWidth(s)).reversed());

        int right = ctx.getScaledWindowWidth() - 2;
        int y = 2;
        for (String s : names) {
            int x = right - font.getWidth(s) - 6;
            ctx.fill(x - 3, y, right, y + 11, 0x90100018);
            ctx.fill(right - 2, y, right, y + 11, 0xFFAA00FF);
            ctx.drawTextWithShadow(font, s, x, y + 2, 0xFFBB77FF);
            y += 11;
        }

        // base markers across the top of the screen, pointing toward each base
        if (AnarchyClient.Module.CHUNKFINDER.on) {
            var view = mc.getCameraEntity();
            int width = ctx.getScaledWindowWidth();
            var nearest = ChunkFinder.found.keySet().stream()
                    .sorted(Comparator.comparingDouble((net.minecraft.util.math.ChunkPos c) ->
                            Math.hypot(c.getStartX() + 8 - view.getX(), c.getStartZ() + 8 - view.getZ())))
                    .limit((long) Settings.chunkMarkers.value).toList();
            int row = 24;
            for (var c : nearest) {
                double dx = c.getStartX() + 8 - view.getX(), dz = c.getStartZ() + 8 - view.getZ();
                double turn = Math.toDegrees(Math.atan2(-dx, dz)) - view.getYaw();
                turn = ((turn % 360) + 540) % 360 - 180; // -180..180, 0 = straight ahead
                String text = "BASE " + (int) Math.hypot(dx, dz) + "m";
                if (turn < -50) text = "<< " + text;
                else if (turn > 50) text = text + " >>";
                int x = (int) (width / 2 + Math.max(-50, Math.min(50, turn)) / 50 * (width / 2 - 50));
                ctx.drawTextWithShadow(font, text, x - font.getWidth(text) / 2, row, 0xFFFF5555);
                row += 11;
            }
        }
        int py = 18;

        // players below Y 0, on the left
        if (!AnarchyClient.Module.PLAYERFINDER.on) return;
        int others = 0, matching = 0;
        for (var p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            others++;
            if (p.getY() < Settings.playerY.value) matching++;
        }
        ctx.drawTextWithShadow(font, String.format("PlayerFinder: %d below Y %s, %d loaded in total",
                matching, Settings.playerY.text(), others), 4, py, 0xFFFFFFFF);
        py += 11;
        for (var p : mc.world.getPlayers()) {
            if (p == mc.player || p.getY() >= Settings.playerY.value) continue;
            ctx.drawTextWithShadow(font, String.format("%s  %d %d %d  (%dm)",
                    p.getName().getString(), p.getBlockX(), p.getBlockY(), p.getBlockZ(),
                    (int) mc.player.distanceTo(p)), 4, py, 0xFFFF5555);
            py += 11;
        }
        for (var e : LastSeen.lost(mc).entrySet()) {
            var v = e.getValue().pos();
            long ago = (System.currentTimeMillis() - e.getValue().time()) / 1000;
            ctx.drawTextWithShadow(font, String.format("LAST SEEN %s  %d %d %d  (%ds ago)",
                    e.getKey(), (int) Math.floor(v.x), (int) Math.floor(v.y), (int) Math.floor(v.z), ago),
                    4, py, 0xFFFFDD00);
            py += 11;
        }
    }
}
