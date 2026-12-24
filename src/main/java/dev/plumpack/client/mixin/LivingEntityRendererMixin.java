package dev.plumpack.client.mixin;

import dev.plumpack.client.PlumPackFeatures;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies HitColor to the actual player model color instead of drawing a
 * colored bounding box around the entity.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "getMixColor", at = @At("RETURN"), cancellable = true)
    private void plumpack$applyHitColor(LivingEntityRenderState state,
                                        CallbackInfoReturnable<Integer> cir) {
        if (!PlumPackFeatures.hitColor || !state.hurt || state.entityType != EntityType.PLAYER) return;

        int alpha = Math.max(0, Math.min(255, Math.round(PlumPackFeatures.hitColorAlpha * 255.0F)));
        cir.setReturnValue((alpha << 24) | (PlumPackFeatures.hitColorRgb & 0xFFFFFF));
    }
}
