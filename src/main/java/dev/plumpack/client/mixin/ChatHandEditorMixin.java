package dev.plumpack.client.mixin;

import dev.plumpack.client.HandEditorController;
import dev.plumpack.client.PlumPackConfig;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds direct mouse editing while the normal Minecraft chat is open. */
@Mixin(ChatScreen.class)
public abstract class ChatHandEditorMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void plumpack$beginHandDrag(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (HandEditorController.begin(click.x(), click.y(), click.button(),
                client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight())) {
            cir.setReturnValue(true);
        }
    }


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

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void plumpack$scaleHand(double mouseX, double mouseY, double horizontalAmount,
            double verticalAmount, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (HandEditorController.scroll(mouseX, mouseY, verticalAmount,
                client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void plumpack$renderHandEditor(DrawContext context, int mouseX, int mouseY,
            float deltaTicks, CallbackInfo ci) {
        HandEditorController.renderOverlay(context, ((ChatScreen) (Object) this).width,
                ((ChatScreen) (Object) this).height, mouseX, mouseY);
    }

    @Inject(method = "removed", at = @At("TAIL"))
    private void plumpack$saveHandSettings(CallbackInfo ci) {
        PlumPackConfig.save();
    }
}
