package dev.plumpack.client.mixin;

import dev.plumpack.client.HandEditorController;
import dev.plumpack.client.PlumPackConfig;
import dev.plumpack.client.PlumBindManager;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Adds direct mouse editing while the normal Minecraft chat is open. */
@Mixin(ChatScreen.class)
public abstract class ChatHandEditorMixin {
    @Inject(method = "sendMessage", at = @At("HEAD"), cancellable = true)
    private void plumpack$handleBindCommands(String chatText, boolean addToHistory, CallbackInfo ci) {
        if (PlumBindManager.handleChatCommand(chatText, MinecraftClient.getInstance())) ci.cancel();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void plumpack$beginHandDrag(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (HandEditorController.begin(click.x(), click.y(), click.button(),
                client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight())) {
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
        HandEditorController.updateDrag(mouseX, mouseY, GLFW.glfwGetMouseButton(MinecraftClient.getInstance().getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS);
        HandEditorController.renderOverlay(context, ((ChatScreen) (Object) this).width,
                ((ChatScreen) (Object) this).height, mouseX, mouseY);
    }

    @Inject(method = "removed", at = @At("TAIL"))
    private void plumpack$saveHandSettings(CallbackInfo ci) {
        HandEditorController.release();
        PlumPackConfig.save();
    }
}
