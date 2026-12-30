package me.anarchy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class AnarchyClient implements ClientModInitializer {
    enum Module {
        FLY("Fly", GLFW.GLFW_KEY_G),
        KILLAURA("KillAura", GLFW.GLFW_KEY_R),
        NOFALL("NoFall", GLFW.GLFW_KEY_N),
        SPRINT("AutoSprint", GLFW.GLFW_KEY_V),
        FULLBRIGHT("Fullbright", GLFW.GLFW_KEY_B),
        CHUNKFINDER("ChunkFinder", GLFW.GLFW_KEY_C),
        PLAYERFINDER("PlayerFinder", GLFW.GLFW_KEY_P),
        FREECAM("Freecam", GLFW.GLFW_KEY_U);

        final String label;
        final int defaultKey;
        KeyBinding key;
        boolean on;
        Module(String label, int defaultKey) { this.label = label; this.defaultKey = defaultKey; }
    }

    static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of("anarchyclient", "main"));

    @Override
    public void onInitializeClient() {
        for (Module m : Module.values()) {
            m.key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                m.label, InputUtil.Type.KEYSYM, m.defaultKey, CATEGORY));
        }
        Swing.register();
        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Open menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menuKey.wasPressed()) {
                if (mc.player != null && mc.currentScreen == null) mc.setScreen(new Menu());
            }
        });
        Render.register();
        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            if (Freecam.camera == null) return;
            for (KeyBinding k : new KeyBinding[]{mc.options.attackKey, mc.options.useKey}) {
                while (k.wasPressed()) { }
                k.setPressed(false);
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudElementRegistry.addLast(Identifier.of("anarchyclient", "hud"),
                (ctx, counter) -> Hud.render(ctx));
    }

    private void tick(MinecraftClient mc) {
        var player = mc.player;
        if (player == null || mc.world == null || mc.interactionManager == null) {
            Module.FREECAM.on = false;
            Freecam.stop(mc);
            return;
        }

        for (Module m : Module.values()) {
            while (m.key.wasPressed()) {
                m.on = !m.on;
                if (!m.on) disable(m, mc);
            }
        }

        if (Module.CHUNKFINDER.on) ChunkFinder.tick(mc);
        if (Module.FREECAM.on && (!player.isAlive() || (Settings.camStopOnHit.on() && player.hurtTime > 0)
                || (Freecam.camera != null && Freecam.camera.getEntityWorld() != mc.world))) {
            Module.FREECAM.on = false; // hit, died or changed world
            Freecam.stop(mc);
        }
        if (Module.FREECAM.on) Freecam.tick(mc);
        Swing.tick();
        if (Module.PLAYERFINDER.on) LastSeen.tick(mc);
        if (Module.FLY.on) fly(mc);
        if (Module.NOFALL.on && !player.isOnGround()) {
            // never drop 3+ blocks in one tick, or one step alone would hurt
            var v = player.getVelocity();
            if (v.y < -2.5) player.setVelocity(v.x, -2.5, v.z);
            if (player.fallDistance > Settings.fallDistance.value) {
                player.networkHandler.sendPacket(
                        new PlayerMoveC2SPacket.OnGroundOnly(true, player.horizontalCollision));
            }
        }
        if (Module.SPRINT.on && (player.forwardSpeed > 0
                || (Settings.sprintAll.on() && player.sidewaysSpeed != 0)
                || (Settings.sprintAll.on() && player.forwardSpeed < 0)) && !player.horizontalCollision) {
            player.setSprinting(true);
        }
        if (Module.FULLBRIGHT.on) {
            player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.NIGHT_VISION, 400, 0, false, false, Settings.brightIcon.on()));
        }
        if (Module.KILLAURA.on && !Module.FREECAM.on && mc.currentScreen == null
                && player.getAttackCooldownProgress(0f) >= 1f) {
            for (Entity e : mc.world.getEntities()) {
                boolean friendly = e instanceof MerchantEntity
                        || (e instanceof TameableEntity pet && pet.isTamed());
                boolean target = (e instanceof PlayerEntity && Settings.auraPlayers.on())
                        || (e instanceof MobEntity && Settings.auraMobs.on()
                        && !(friendly && Settings.auraPets.on()));
                double range = Settings.auraRange.value;
                if (e != player && target && e.isAlive()
                        && e.getBoundingBox().squaredMagnitude(player.getEyePos()) <= range * range) {
                    mc.interactionManager.attackEntity(player, e);
                    player.swingHand(Hand.MAIN_HAND);
                    break;
                }
            }
        }
    }

    // sets velocity directly, so it starts and stops instantly
    private void fly(MinecraftClient mc) {
        var player = mc.player;
        var o = mc.options;
        Vec3d move = Vec3d.ZERO;
        double up = 0;
        if (mc.currentScreen == null && !Module.FREECAM.on) { // otherwise just hover
            Vec3d forward = Vec3d.fromPolar(0, player.getYaw());
            Vec3d right = Vec3d.fromPolar(0, player.getYaw() + 90);
            if (o.forwardKey.isPressed()) move = move.add(forward);
            if (o.backKey.isPressed()) move = move.subtract(forward);
            if (o.rightKey.isPressed()) move = move.add(right);
            if (o.leftKey.isPressed()) move = move.subtract(right);
            if (o.jumpKey.isPressed()) up += Settings.flyVertical.value;
            if (o.sneakKey.isPressed()) up -= Settings.flyVertical.value;
        }
        double speed = Settings.flySpeed.value;
        if (Settings.flySprint.on() && o.sprintKey.isPressed()) speed *= 2;
        move = move.normalize().multiply(speed); // diagonals are not faster
        player.setVelocity(move.x, up, move.z);
    }

    static void disable(Module m, MinecraftClient mc) {
        var player = mc.player;
        if (m == Module.FULLBRIGHT) player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        if (m == Module.CHUNKFINDER) ChunkFinder.clear();
        if (m == Module.FREECAM) Freecam.stop(mc);
    }
}
