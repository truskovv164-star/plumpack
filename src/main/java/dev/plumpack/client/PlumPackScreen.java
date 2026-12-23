package dev.plumpack.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class PlumPackScreen extends Screen {
    private static final int BACKGROUND = 0xFF08080A;
    private static final int PANEL = 0xF20B0B0D;
    private static final int PANEL_EDGE = 0xFF29292F;
    private static final int TEXT = 0xFFF2F2F4;
    private static final int MUTED = 0xFF92929B;
    private static final int ACCENT = 0xFFB36BFF;

    public PlumPackScreen() {
        super(Text.literal("PlumPack"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Use a solid AMOLED background instead of Screen.renderBackground().
        // The latter requests a blur pass and can crash when another screen
        // component has already blurred during the same frame.
        context.fill(0, 0, width, height, BACKGROUND);

        int left = (width - 330) / 2;
        int top = (height - 210) / 2;
        int right = left + 330;
        int bottom = top + 210;

        context.fill(left, top, right, bottom, PANEL);
        context.fill(left, top, right, top + 1, PANEL_EDGE);
        context.fill(left, bottom - 1, right, bottom, PANEL_EDGE);
        context.fill(left, top, left + 1, bottom, PANEL_EDGE);
        context.fill(right - 1, top, right, bottom, PANEL_EDGE);

        context.fill(left + 16, top + 16, left + 19, top + 39, ACCENT);
        context.drawText(textRenderer, "PLUMPACK", left + 28, top + 17, TEXT, false);
        context.drawText(textRenderer, "CLIENT  /  1.21.11", left + 28, top + 29, MUTED, false);

        context.drawText(textRenderer, "CLIENT GUI FOUNDATION", left + 18, top + 62, ACCENT, false);
        context.drawText(textRenderer, "Right Shift  -  close with Escape", left + 18, top + 84, TEXT, false);
        context.drawText(textRenderer, "AMOLED theme is the default.", left + 18, top + 105, MUTED, false);
        context.drawText(textRenderer, "Modules and theme controls are being added.", left + 18, top + 119, MUTED, false);

        context.fill(left + 18, bottom - 43, right - 18, bottom - 42, PANEL_EDGE);
        context.drawText(textRenderer, "VISUALS     HUD     PERFORMANCE     THEMES",
                left + 18, bottom - 29, TEXT, false);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
