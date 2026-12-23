package dev.plumpack.client.mixin;

import dev.plumpack.client.PlumPackFeatures;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies the selected aspect ratio to the world projection while leaving the
 * HUD and GUI at the native display resolution. The framebuffer still fills
 * the complete window, producing the classic stretched effect.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererAspectRatioMixin {
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void plumpack$applyStretchedAspect(float tickProgress,
                                                CallbackInfoReturnable<Matrix4f> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getWindow() == null) {
            return;
        }

        int framebufferWidth = client.getWindow().getFramebufferWidth();
        int framebufferHeight = client.getWindow().getFramebufferHeight();
        if (framebufferWidth <= 0 || framebufferHeight <= 0) {
            return;
        }

        double targetAspect = PlumPackFeatures.aspectRatio;
        if (!Double.isFinite(targetAspect) || targetAspect <= 0.0) {
            return;
        }

        double displayAspect = (double) framebufferWidth / (double) framebufferHeight;
        float horizontalStretch = (float) (displayAspect / targetAspect);
        if (Math.abs(horizontalStretch - 1.0F) < 0.0001F) {
            return;
        }

        Matrix4f projection = new Matrix4f(cir.getReturnValue());
        projection.m00(projection.m00() * horizontalStretch);
        cir.setReturnValue(projection);
    }
}
