package dev.plumpack.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/**
 * Account UI shell. Real account authentication remains owned by the launcher;
 * this screen deliberately does not fabricate Microsoft credentials or tokens.
 */
public final class PlumAccountsScreen extends Screen {
    private final Screen parent;

    public PlumAccountsScreen(Screen parent) {
        super(Text.literal("Plum Client Accounts"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int w = 260;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 54;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Back"),
                button -> this.client.setScreen(this.parent))
                .dimensions(x, y + 104, w, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xFF000000);
        context.fill(0, 0, this.width, this.height, 0x30105AA8);
        int center = this.width / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("PLUM CLIENT / ACCOUNTS"),
                center, this.height / 2 - 72, 0xFF42A5FF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Account sign-in and profile switching are managed by your launcher."),
                center, this.height / 2 - 42, 0xFFE6F2FF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Use an official account or a launcher-supported offline profile."),
                center, this.height / 2 - 26, 0xFF9AB8D8);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
