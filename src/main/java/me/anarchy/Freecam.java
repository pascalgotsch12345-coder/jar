package me.anarchy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Freecam {
    public static OtherClientPlayerEntity camera;

    static void tick(MinecraftClient mc) {
        if (camera == null) {
            var p = mc.player;
            camera = new OtherClientPlayerEntity(mc.world, p.getGameProfile());
            camera.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ(), p.getYaw(), p.getPitch());
            camera.setHeadYaw(p.getYaw());
            p.input = new Input(); // body ignores the keyboard
            mc.setCameraEntity(camera);
            mc.chunkCullingEnabled = false;
        }
        camera.resetPosition();
        if (mc.currentScreen != null) return;
        var o = mc.options;
        Vec3d forward = Vec3d.fromPolar(0, camera.getYaw());
        Vec3d right = Vec3d.fromPolar(0, camera.getYaw() + 90);
        Vec3d move = Vec3d.ZERO;
        if (o.forwardKey.isPressed()) move = move.add(forward);
        if (o.backKey.isPressed()) move = move.subtract(forward);
        if (o.rightKey.isPressed()) move = move.add(right);
        if (o.leftKey.isPressed()) move = move.subtract(right);
        if (o.jumpKey.isPressed()) move = move.add(0, 1, 0);
        if (o.sneakKey.isPressed()) move = move.add(0, -1, 0);
        camera.setPosition(camera.getEntityPos().add(move.multiply(Settings.camSpeed.value)));
    }

    static void stop(MinecraftClient mc) {
        if (camera == null) return;
        camera = null;
        mc.chunkCullingEnabled = true;
        if (mc.player != null) {
            mc.player.input = new KeyboardInput(mc.options);
            mc.setCameraEntity(mc.player);
        }
    }
}
