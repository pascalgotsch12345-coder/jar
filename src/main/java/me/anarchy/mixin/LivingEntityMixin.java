package me.anarchy.mixin;

import me.anarchy.Swing;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void slowSwing(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this == MinecraftClient.getInstance().player) {
            // 100% = normal, 0% = ten times slower (animation only)
            float speed = Math.max(Swing.percent / 100f, 0.1f);
            cir.setReturnValue(Math.round(cir.getReturnValue() / speed));
        }
    }
}
