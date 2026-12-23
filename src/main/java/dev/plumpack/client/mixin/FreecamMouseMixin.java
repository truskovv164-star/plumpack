package dev.plumpack.client.mixin;

import dev.plumpack.client.PlumPackFeatures;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class FreecamMouseMixin {
    @Shadow private double cursorDeltaX;
    @Shadow private double cursorDeltaY;

    @Inject(method = "updateMouse", at = @At("HEAD"), cancellable = true)
    private void plumpack$freecamLook(double timeDelta, CallbackInfo ci) {
        if (PlumPackFeatures.freecam && PlumPackFeatures.freecamInitialized) {
            PlumPackFeatures.freecamYaw += (float) (cursorDeltaX * 0.15);
            PlumPackFeatures.freecamPitch = Math.max(-89.0F, Math.min(89.0F,
                    PlumPackFeatures.freecamPitch + (float) (cursorDeltaY * 0.15)));
            cursorDeltaX = 0.0;
            cursorDeltaY = 0.0;
            ci.cancel();
            return;
        }
        if (PlumPackFeatures.freelook) {
            PlumPackFeatures.freelookYaw += (float) (cursorDeltaX * 0.15);
            PlumPackFeatures.freelookPitch = Math.max(-89.0F, Math.min(89.0F,
                    PlumPackFeatures.freelookPitch + (float) (cursorDeltaY * 0.15)));
            cursorDeltaX = 0.0;
            cursorDeltaY = 0.0;
            ci.cancel();
        }
    }
}
