package dev.plumpack.client.mixin;

import dev.plumpack.client.HandEditorController;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hooks inherited screen mouse-drag methods on the class that actually declares them. */
@Mixin(Screen.class)
public abstract class ScreenHandEditorMixin {
    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void plumpack$dragHand(Click click, double offsetX, double offsetY,
            CallbackInfoReturnable<Boolean> cir) {
        if (HandEditorController.drag(offsetX, offsetY)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void plumpack$releaseHand(Click click, CallbackInfoReturnable<Boolean> cir) {
        if (HandEditorController.release()) {
            cir.setReturnValue(true);
        }
    }
}
