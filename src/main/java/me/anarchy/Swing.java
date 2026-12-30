package me.anarchy;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class Swing {
    public static int percent = 100;
    private static KeyBinding slower, faster;

    static void register() {
        slower = key("Swing slower", GLFW.GLFW_KEY_LEFT);
        faster = key("Swing faster", GLFW.GLFW_KEY_RIGHT);
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(name, InputUtil.Type.KEYSYM, code, AnarchyClient.CATEGORY));
    }

    static void tick() {
        while (slower.wasPressed()) percent = Math.max(0, percent - 10);
        while (faster.wasPressed()) percent = Math.min(100, percent + 10);
    }
}
