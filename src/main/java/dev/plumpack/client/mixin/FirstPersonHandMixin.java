package dev.plumpack.client.mixin;

import dev.plumpack.client.HandEditorController;
import dev.plumpack.client.PlumPackFeatures;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies transforms to the real first-person arm and held item render. */
@Mixin(HeldItemRenderer.class)
public abstract class FirstPersonHandMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void plumpack$pushHandTransform(AbstractClientPlayerEntity player, float tickProgress,
            float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress,
            MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        if (PlumPackFeatures.freecam) { ci.cancel(); return; }
        boolean main = hand == Hand.MAIN_HAND;
        matrices.push();
        matrices.translate(HandEditorController.translateX(main), HandEditorController.translateY(main), 0.0);
        float scale = HandEditorController.scale(main);
        matrices.scale(scale, scale, scale);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void plumpack$popHandTransform(AbstractClientPlayerEntity player, float tickProgress,
            float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress,
            MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
