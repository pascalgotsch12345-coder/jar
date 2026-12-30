package me.anarchy.mixin;

import me.anarchy.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void freecamLook(double dx, double dy, CallbackInfo ci) {
        if (Freecam.camera != null && (Object) this == MinecraftClient.getInstance().player) {
            Freecam.camera.changeLookDirection(dx, dy);
            Freecam.camera.headYaw = Freecam.camera.getYaw();
            Freecam.camera.lastHeadYaw = Freecam.camera.getYaw();
            ci.cancel();
        }
    }
}
