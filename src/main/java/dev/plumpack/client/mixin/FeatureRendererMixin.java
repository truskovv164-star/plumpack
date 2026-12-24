package dev.plumpack.client.mixin;

import dev.plumpack.client.PlumPackFeatures;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Full HitColor mode also tints player feature layers (armor and cosmetics).
 * Skin mode intentionally leaves these layers untouched.
 */
@Mixin(FeatureRenderer.class)
public abstract class FeatureRendererMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static int plumpack$tintFullMode(int original, Model<?> model, Identifier texture,
                                             MatrixStack matrices, OrderedRenderCommandQueue queue,
                                             int light, LivingEntityRenderState state, int queueOrder) {
        if (!PlumPackFeatures.hitColor || PlumPackFeatures.hitColorMode != 1
                || !state.hurt || state.entityType != EntityType.PLAYER) return original;
        int alpha = Math.max(0, Math.min(255, Math.round(PlumPackFeatures.hitColorAlpha * 255.0F)));
        return (alpha << 24) | (PlumPackFeatures.hitColorRgb & 0xFFFFFF);
    }
}
