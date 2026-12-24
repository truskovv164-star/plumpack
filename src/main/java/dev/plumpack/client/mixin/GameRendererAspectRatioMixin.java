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
 * Changes the actual perspective matrix used by the 3D world.
 *
 * Do not inject into GameRenderer#getProjectionMatrix(float): in 1.21.11
 * Yarn this is the projection used for culling, not the main world projection.
 * The world uses getBasicProjectionMatrix(float) to build its projection.
 *
 * The HUD has a separate orthographic projection and is therefore left alone.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererAspectRatioMixin {
    @Inject(method = "getBasicProjectionMatrix(F)Lorg/joml/Matrix4f;",
            at = @At("RETURN"), cancellable = true)
    private void plumpack$applyStretchedAspect(float fovDegrees,
                                                CallbackInfoReturnable<Matrix4f> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!PlumPackFeatures.aspectRatioEnabled || client == null || client.world == null || client.getWindow() == null) {
            return;
        }

        int framebufferWidth = client.getWindow().getFramebufferWidth();
        int framebufferHeight = client.getWindow().getFramebufferHeight();
        if (framebufferWidth <= 0 || framebufferHeight <= 0) {
            return;
        }

        double targetAspect = PlumPackFeatures.aspectRatio;
        if (!Double.isFinite(targetAspect) || targetAspect < 1.0 || targetAspect > 2.5) {
            return;
        }

        double displayAspect = (double) framebufferWidth / (double) framebufferHeight;
        float horizontalStretch = (float) (displayAspect / targetAspect);
        if (!Float.isFinite(horizontalStretch) || horizontalStretch <= 0.0F
                || Math.abs(horizontalStretch - 1.0F) < 0.0001F) {
            return;
        }

        Matrix4f projection = new Matrix4f(cir.getReturnValue());
        projection.m00(projection.m00() * horizontalStretch);
        cir.setReturnValue(projection);
    }
}
