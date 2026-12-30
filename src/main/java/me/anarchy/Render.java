package me.anarchy;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.client.render.DrawStyle;

/** Beams, boxes and lines, all visible through walls. */
public class Render {
    static void register() {
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(ctx -> {
            var mc = MinecraftClient.getInstance();
            if (mc.world == null || mc.player == null) return;

            if (AnarchyClient.Module.CHUNKFINDER.on && Settings.chunkBeams.on()) {
                for (var c : ChunkFinder.found.keySet()) {
                    beam(mc, c.getStartX() + 8, c.getStartZ() + 8, 0x70FF0000);
                }
            }
            if (!AnarchyClient.Module.PLAYERFINDER.on) return;

            float delta = mc.getRenderTickCounter().getTickProgress(false);
            var view = mc.getCameraEntity();
            Vec3d start = view.getLerpedPos(delta).add(0, view.getStandingEyeHeight(), 0)
                    .add(view.getRotationVector()); // just ahead of the crosshair
            for (var p : mc.world.getPlayers()) {
                if (p == mc.player || p.getY() >= Settings.playerY.value) continue;
                Vec3d at = p.getLerpedPos(delta);
                if (Settings.playerBoxes.on()) GizmoDrawing.box(new Box(at.x - 0.35, at.y, at.z - 0.35,
                                at.x + 0.35, at.y + 1.85, at.z + 0.35),
                        DrawStyle.stroked(0xFFFF2222)).ignoreOcclusion();
                if (Settings.playerLines.on()) GizmoDrawing.line(start, at.add(0, 0.9, 0), 0xFFFF2222, 2f).ignoreOcclusion();
                if (Settings.playerBeams.on()) beam(mc, at.x, at.z, 0x70FF0000);
            }
            if (!Settings.playerBeams.on()) return;
            for (var spot : LastSeen.lost(mc).values()) {
                beam(mc, spot.pos().x, spot.pos().z, 0x70FFDD00);
            }
        });
    }

    private static void beam(MinecraftClient mc, double x, double z, int color) {
        GizmoDrawing.box(new Box(x - 0.3, mc.world.getBottomY(), z - 0.3, x + 0.3, 320, z + 0.3),
                DrawStyle.filled(color)).ignoreOcclusion();
    }
}
