package dev.plumpack.client.mixin;

import dev.plumpack.client.PlumPackSounds;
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
        int wide = menuPanelWidth() - 48;
        int half = (wide - 10) / 2;
        int x = menuPanelX() + 24;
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
        PlumPackSounds.menuOpen();
    }

    private int menuPanelWidth() {
        return Math.max(280, Math.min(370, this.width - 32));
    }

    private int menuPanelX() {
        return this.width < 760 ? (this.width - menuPanelWidth()) / 2 : Math.max(28, this.width / 12);
    }

    private int menuPanelY() {
        return Math.max(18, (this.height - 430) / 2);
    }

    private int menuY() {
        return menuPanelY() + 164;
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void plumpack$drawBranding(DrawContext context, int mouseX, int mouseY,
                                       float delta, CallbackInfo ci) {
        int px = menuPanelX();
        int py = menuPanelY();
        int pw = menuPanelWidth();
        int ph = Math.min(430, this.height - 36);
        int buttonX = px + 24;
        int buttonY = menuY();
        int buttonW = pw - 48;
        int half = (buttonW - 10) / 2;

        // Pulse-inspired dark panel, rebranded entirely for PlumPack.
        context.fill(px - 1, py - 1, px + pw + 1, py + ph + 1, 0xA66E35A8);
        context.fill(px, py, px + pw, py + ph, 0xE9090812);
        context.fill(px, py, px + 3, py + ph, 0xFF9B55E8);
        context.fill(px + 18, py + 18, px + 58, py + 58, 0xFF241632);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("✦"), px + 38, py + 27, 0xFFD8A8FF);
        context.drawTextWithShadow(this.textRenderer, "PlumPack", px + 72, py + 22, 0xFFF7F0FF);
        context.drawTextWithShadow(this.textRenderer, "CLIENT  •  FABRIC 1.21.11", px + 72, py + 40, 0xFFBDA9D2);
        context.fill(px + 22, py + 88, px + pw - 22, py + 89, 0x553F3150);
        context.drawTextWithShadow(this.textRenderer, "ИГРА", px + 24, py + 108, 0xFFB36BFF);

        plumpack$button(context, buttonX, buttonY, buttonW, 42, "ОДИНОЧНАЯ ИГРА", mouseX, mouseY, true);
        plumpack$button(context, buttonX, buttonY + 52, buttonW, 42, "СЕТЕВАЯ ИГРА", mouseX, mouseY, false);
        plumpack$button(context, buttonX, buttonY + 104, half, 38, "НАСТРОЙКИ", mouseX, mouseY, false);
        plumpack$button(context, buttonX + half + 10, buttonY + 104, half, 38, "ВЫЙТИ", mouseX, mouseY, false);
        plumpack$button(context, this.width - 166, 18, 148, 30, "✈ РАЗРАБОТЧИК", mouseX, mouseY, false);

        if (this.width >= 760) {
            int hx = px + pw + 46;
            int hy = py + 42;
            int hw = Math.max(180, this.width - hx - 42);
            int hh = Math.min(330, ph - 70);
            context.fill(hx - 1, hy - 1, hx + hw + 1, hy + hh + 1, 0x665C3A78);
            context.fill(hx, hy, hx + hw, hy + hh, 0xB90A0814);
            context.drawTextWithShadow(this.textRenderer, "WELCOME TO", hx + 28, hy + 34, 0xFFBDA9D2);
            context.drawTextWithShadow(this.textRenderer, "PLUMPACK", hx + 28, hy + 62, 0xFFF7F0FF);
            context.fill(hx + 28, hy + 92, hx + hw - 28, hy + 94, 0xFF8F43DB);
            context.drawTextWithShadow(this.textRenderer, "ТВОЙ МИР — ТВОИ ПРАВИЛА", hx + 28, hy + 116, 0xFFD8A8FF);
            context.drawTextWithShadow(this.textRenderer, "Клиентские функции, визуалы", hx + 28, hy + 154, 0xFFD5C9E2);
            context.drawTextWithShadow(this.textRenderer, "и настройки в одном месте.", hx + 28, hy + 170, 0xFFD5C9E2);
            context.drawTextWithShadow(this.textRenderer, "RIGHT SHIFT  •  CLICK GUI", hx + 28, hy + hh - 38, 0xFFB36BFF);
        }

        context.drawTextWithShadow(this.textRenderer, "Minecraft 1.21.11  •  PlumPack", 12, this.height - 18, 0xFFD0B6E8);
        context.drawTextWithShadow(this.textRenderer, "PLUM PACK", this.width - this.textRenderer.getWidth("PLUM PACK") - 12, this.height - 18, 0xFFB36BFF);
    }

    private void plumpack$button(DrawContext context, int x, int y, int w, int h,
                                 String label, int mouseX, int mouseY, boolean primary) {
        boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        int border = hovered ? 0xFFE0B6FF : 0xFF7135B5;
        int fill = primary ? (hovered ? 0xFF8738E8 : 0xFF6420C5) : (hovered ? 0xFF28183B : 0xF00D0918);
        context.fill(x, y, x + w, y + h, border);
        context.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
        context.fill(x + 2, y + 2, x + w - 2, y + 3, 0x66D9A5FF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(label), x + w / 2, y + (h - 8) / 2, 0xFFF7F0FF);
    }
}
