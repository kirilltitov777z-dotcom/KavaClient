package kava.client.mixin;

import kava.client.module.ModuleManager;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Отключает тряску камеры при уроне, пока включён NoHurtCam.
 */
@Mixin(GameRenderer.class)
public class HurtCamMixin {

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void kava$noHurtTilt(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        var module = ModuleManager.get("NoHurtCam");
        if (module != null && module.isEnabled()) {
            ci.cancel();
        }
    }
}
