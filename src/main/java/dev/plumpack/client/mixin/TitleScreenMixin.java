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

    protected TitleScreenMixin(Text title) { super(title); }

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void plumpack$drawBackground(DrawContext context, int mouseX, int mouseY,
                                         float delta, CallbackInfo ci) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, PLUMPACK_BACKGROUND,
                0, 0, 0.0F, 0.0F, this.width, this.height, 1672, 941);
        context.fill(0, 0, this.width, this.height, 0x52050012);
        ci.cancel();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void plumpack$buildMenu(CallbackInfo ci) {
        // Replace every vanilla title-screen widget: no hidden duplicate buttons.
        this.clearChildren();
        MinecraftClient client = MinecraftClient.getInstance();
        int wide = Math.max(220, Math.min(340, this.width - 48));
        int half = (wide - 10) / 2;
        int x = (this.width - wide) / 2;
        int y = menuY();

        this.addDrawableChild(ButtonWidget.builder(Text.empty(),
                button -> client.setScreen(new SelectWorldScreen((Screen) (Object) this)))
                .dimensions(x, y, wide, 38).build());
        this.addDrawableChild(ButtonWidget.builder(Text.empty(),
                button -> client.setScreen(new MultiplayerScreen((Screen) (Object) this)))
                .dimensions(x, y + 46, wide, 38).build());
        this.addDrawableChild(ButtonWidget.builder(Text.empty(),
                button -> client.setScreen(new OptionsScreen((Screen) (Object) this, client.options)))
                .dimensions(x, y + 94, half, 36).build());
        this.addDrawableChild(ButtonWidget.builder(Text.empty(),
                button -> client.scheduleStop())
                .dimensions(x + half + 10, y + 94, half, 36).build());
        this.addDrawableChild(ButtonWidget.builder(Text.empty(),
                button -> Util.getOperatingSystem().open("https://t.me/plumstingray"))
                .dimensions(this.width - 166, 18, 148, 30).build());
    }

    private int menuY() {
        // Keep the action group directly under the PlumPack branding instead of
        // pushing it toward the bottom on 16:9 and ultrawide displays.
        int logoY = Math.max(24, this.height / 9);
        int desired = logoY + 148;
        int lowestSafe = this.height - 150;
        return Math.max(logoY + 104, Math.min(desired, lowestSafe));
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void plumpack$drawBranding(DrawContext context, int mouseX, int mouseY,
                                       float delta, CallbackInfo ci) {
        int center = this.width / 2;
        int logoY = Math.max(24, this.height / 9);
        int y = menuY();
        int wide = Math.max(220, Math.min(340, this.width - 48));
        int half = (wide - 10) / 2;
        int x = center - wide / 2;

        // Mask the vanilla logo/splash area, then draw one PlumPack identity.
        context.fill(center - 230, logoY - 12, center + 230, logoY + 128, 0x76060014);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("✦"),
                center, logoY + 2, 0xFFB36BFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("P"),
                center, logoY + 24, 0xFFD8A8FF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("PlumPack"),
                center, logoY + 66, 0xFFF7F0FF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("P L A Y   D I F F E R E N T"),
                center, logoY + 91, 0xFFCE9BFF);

        plumpack$button(context, x, y, wide, 38, "ОДИНОЧНАЯ ИГРА", mouseX, mouseY, true);
        plumpack$button(context, x, y + 46, wide, 38, "СЕТЕВАЯ ИГРА", mouseX, mouseY, false);
        plumpack$button(context, x, y + 94, half, 36, "НАСТРОЙКИ", mouseX, mouseY, false);
        plumpack$button(context, x + half + 10, y + 94, half, 36, "ВЫЙТИ", mouseX, mouseY, false);
        plumpack$button(context, this.width - 166, 18, 148, 30, "✈ РАЗРАБОТЧИК", mouseX, mouseY, false);

        context.drawTextWithShadow(this.textRenderer, "Minecraft 1.21.11  •  PlumPack",
                12, this.height - 18, 0xFFD0B6E8);
        context.drawTextWithShadow(this.textRenderer, "PLUM PACK",
                this.width - this.textRenderer.getWidth("PLUM PACK") - 12,
                this.height - 18, 0xFFB36BFF);
    }

    private void plumpack$button(DrawContext context, int x, int y, int w, int h,
                                 String label, int mouseX, int mouseY, boolean primary) {
        boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        int border = hovered ? 0xFFE0B6FF : 0xFF7135B5;
        int fill = primary ? (hovered ? 0xFF8738E8 : 0xFF6420C5)
                : (hovered ? 0xFF28183B : 0xF00D0918);
        context.fill(x, y, x + w, y + h, border);
        context.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
        context.fill(x + 2, y + 2, x + w - 2, y + 3, 0x66D9A5FF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(label),
                x + w / 2, y + (h - 8) / 2, 0xFFF7F0FF);
    }
}
