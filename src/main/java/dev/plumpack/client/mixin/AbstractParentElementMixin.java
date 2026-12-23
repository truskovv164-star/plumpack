package dev.plumpack.client.mixin;

import dev.plumpack.client.HandEditorController;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.AbstractParentElement;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Captures drag/release callbacks inherited by ChatScreen from AbstractParentElement. */
@Mixin(AbstractParentElement.class)
public abstract class AbstractParentElementMixin {
    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void plumpack$dragHand(Click click, double offsetX, double offsetY,
            CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ChatScreen && HandEditorController.drag(offsetX, offsetY)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void plumpack$releaseHand(Click click, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ChatScreen && HandEditorController.release()) {
            cir.setReturnValue(true);
        }
    }
}
