package dev.plumpack.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    private static final Identifier PLUMPACK_BACKGROUND =
            Identifier.of("plumpack", "textures/gui/neptune_background.png");

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void plumpack$drawSpaceBackground(DrawContext context, int mouseX, int mouseY,
                                               float delta, CallbackInfo ci) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, PLUMPACK_BACKGROUND,
                0, 0, 0.0F, 0.0F, this.width, this.height, 1672, 941);
        // Darken the scene slightly for the pure-AMOLED look and readable controls.
        context.fill(0, 0, this.width, this.height, 0x35000000);
        ci.cancel();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void plumpack$buildMenu(CallbackInfo ci) {
        // clearChildren() is inherited from Screen; it must not be declared as a
        // @Shadow because TitleScreen does not declare this method itself.
        this.clearChildren();

        MinecraftClient client = MinecraftClient.getInstance();
        // Keep the title menu balanced at both small and large window sizes.
        int buttonWidth = Math.max(240, Math.min(340, this.width - 64));
        int buttonHeight = 38;
        int x = (this.width - buttonWidth) / 2;
        int logoY = Math.max(28, this.height / 7);
        int y = Math.max((int)(this.height * 0.48F), logoY + 126);
        int maxY = this.height - (buttonHeight * 3 + 24);
        y = Math.min(y, Math.max(logoY + 92, maxY));

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Singleplayer"),
                button -> client.setScreen(new SelectWorldScreen((Screen) (Object) this)))
                .dimensions(x, y, buttonWidth, buttonHeight).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Multiplayer"),
                button -> client.setScreen(new MultiplayerScreen((Screen) (Object) this)))
                .dimensions(x, y + 46, buttonWidth, buttonHeight).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Settings"),
                button -> client.setScreen(new OptionsScreen((Screen) (Object) this, client.options)))
                .dimensions(x, y + 92, buttonWidth, buttonHeight).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Accounts"),
                button -> client.setScreen(new PlumAccountsScreen((Screen) (Object) this)))
                .dimensions(18, 18, 124, 28).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("✈ Разработчик"),
                button -> Util.getOperatingSystem().open("https://t.me/plumstingray"))
                .dimensions(this.width - 142, 18, 124, 28).build());
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void plumpack$drawBranding(DrawContext context, int mouseX, int mouseY,
                                        float delta, CallbackInfo ci) {
        int logoY = Math.max(28, this.height / 7);
        // Cover the vanilla title logo and replace it with Plum Client branding.
        int logoWidth = Math.min(390, this.width - 30);
        int left = (this.width - logoWidth) / 2;
        context.fill(left - 8, logoY - 12, left + logoWidth + 8, logoY + 45, 0xA0000000);
        context.fill(this.width / 2 - 26, logoY - 18, this.width / 2 + 26, logoY + 34, 0xFF1A1025);
        context.fill(this.width / 2 - 26, logoY - 18, this.width / 2 - 23, logoY + 34, 0xFFB36BFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("P"),
                this.width / 2, logoY - 5, 0xFFB36BFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("PLUM CLIENT"),
                this.width / 2, logoY + 42, 0xFFF4F0FA);
        context.drawTextWithShadow(this.textRenderer, "Plum Client  •  Minecraft 1.21.11",
                12, this.height - 18, 0xFFB7D9FF);
        context.drawTextWithShadow(this.textRenderer, "PLUMPACK",
                this.width - this.textRenderer.getWidth("PLUMPACK") - 12,
                this.height - 18, 0xFF42A5FF);

        // Paint animated custom surfaces over the clickable vanilla widgets.
        // The widgets underneath keep their original hitboxes and actions.
        int buttonWidth = Math.max(240, Math.min(340, this.width - 64));
        int buttonHeight = 38;
        int buttonX = (this.width - buttonWidth) / 2;
        int y = Math.max((int)(this.height * 0.48F), logoY + 126);
        int maxY = this.height - (buttonHeight * 3 + 24);
        y = Math.min(y, Math.max(logoY + 92, maxY));
        long tick = System.nanoTime();
        plumpack$drawBlueButton(context, buttonX, y, buttonWidth, buttonHeight, "SINGLEPLAYER", mouseX, mouseY, tick);
        plumpack$drawBlueButton(context, buttonX, y + 46, buttonWidth, buttonHeight, "MULTIPLAYER", mouseX, mouseY, tick + 420_000_000L);
        plumpack$drawBlueButton(context, buttonX, y + 92, buttonWidth, buttonHeight, "SETTINGS", mouseX, mouseY, tick + 840_000_000L);
        plumpack$drawBlueButton(context, 18, 18, 124, 28, "ACCOUNTS", mouseX, mouseY, tick + 250_000_000L);
        plumpack$drawBlueButton(context, this.width - 142, 18, 124, 28, "✈ DEVELOPER", mouseX, mouseY, tick + 650_000_000L);
    }

    private void plumpack$drawBlueButton(DrawContext context, int x, int y, int w, int h,
                                          String label, int mouseX, int mouseY, long tick) {
        boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        int border = hovered ? 0xFF48B8FF : 0xFF1768B5;
        int base = hovered ? 0xF00B1B2C : 0xF0060B13;
        context.fill(x, y, x + w, y + h, border);
        context.fill(x + 1, y + 1, x + w - 1, y + h - 1, base);
        context.fill(x + 2, y + 2, x + w - 2, y + 3, hovered ? 0xFF7BD5FF : 0xFF258BE8);
        context.fill(x + 2, y + h - 3, x + w - 2, y + h - 2, 0xFF102C49);

        int sweep = Math.floorMod((int)(tick / 7_000_000L), w + 54) - 27;
        int glowLeft = Math.max(x + 2, Math.min(x + w - 5, x + sweep));
        int glowRight = Math.min(x + w - 2, glowLeft + (hovered ? 34 : 22));
        if (glowRight > glowLeft) {
            context.fill(glowLeft, y + 4, glowRight, y + h - 4,
                    hovered ? 0x383FAEFF : 0x202B82D8);
        }
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(label),
                x + w / 2, y + (h - 8) / 2, hovered ? 0xFFFFFFFF : 0xFFD8EFFF);
    }
}
