package dev.plumpack.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Mouse interaction for moving and scaling the actual first-person hands while chat is open. */
public final class HandEditorController {
    private static int dragging; // 0 = none, 1 = main hand, 2 = off hand, 3 = FPS, 4 = coordinates

    private HandEditorController() {}

    public static boolean begin(double mouseX, double mouseY, int button, int width, int height) {
        if (button != 0 || mouseY >= height - 26) return false;
        if (inside(mouseX, mouseY, hudBounds(width, true))) {
            dragging = 3;
            return true;
        }
        if (inside(mouseX, mouseY, hudBounds(width, false))) {
            dragging = 4;
            return true;
        }
        if (inside(mouseX, mouseY, hudBounds(width, true))) {
            PlumPackFeatures.fpsHudScale = clampScale(PlumPackFeatures.fpsHudScale + (float) amount * 0.06F);
            PlumPackConfig.save();
            return true;
        }
        if (inside(mouseX, mouseY, hudBounds(width, false))) {
            PlumPackFeatures.coordinatesHudScale = clampScale(PlumPackFeatures.coordinatesHudScale + (float) amount * 0.06F);
            PlumPackConfig.save();
            return true;
        }
        if (inside(mouseX, mouseY, bounds(width, height, true))) {
            dragging = 1;
            return true;
        }
        if (inside(mouseX, mouseY, bounds(width, height, false))) {
            dragging = 2;
            return true;
        }
        return false;
    }

    public static boolean drag(double dx, double dy) {
        if (dragging == 3) {
            PlumPackFeatures.fpsHudX = clampScreen(PlumPackFeatures.fpsHudX + (float) dx);
            PlumPackFeatures.fpsHudY = clampScreen(PlumPackFeatures.fpsHudY + (float) dy);
            return true;
        }
        if (dragging == 4) {
            PlumPackFeatures.coordinatesHudX = clampScreen(PlumPackFeatures.coordinatesHudX + (float) dx);
            PlumPackFeatures.coordinatesHudY = clampScreen(PlumPackFeatures.coordinatesHudY + (float) dy);
            return true;
        }
        if (dragging == 1) {
            PlumPackFeatures.mainHandX = clampOffset(PlumPackFeatures.mainHandX + (float) dx);
            PlumPackFeatures.mainHandY = clampOffset(PlumPackFeatures.mainHandY + (float) dy);
            return true;
        }
        if (dragging == 2) {
            PlumPackFeatures.offHandX = clampOffset(PlumPackFeatures.offHandX + (float) dx);
            PlumPackFeatures.offHandY = clampOffset(PlumPackFeatures.offHandY + (float) dy);
            return true;
        }
        return false;
    }

    public static boolean release() {
        if (dragging == 0) return false;
        dragging = 0;
        PlumPackConfig.save();
        return true;
    }

    public static boolean scroll(double mouseX, double mouseY, double amount, int width, int height) {
        if (inside(mouseX, mouseY, bounds(width, height, true))) {
            PlumPackFeatures.mainHandScale = clampScale(PlumPackFeatures.mainHandScale + (float) amount * 0.06F);
            PlumPackConfig.save();
            return true;
        }
        if (inside(mouseX, mouseY, bounds(width, height, false))) {
            PlumPackFeatures.offHandScale = clampScale(PlumPackFeatures.offHandScale + (float) amount * 0.06F);
            PlumPackConfig.save();
            return true;
        }
        return false;
    }

    public static void renderOverlay(DrawContext context, int width, int height, int mouseX, int mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        Bounds main = bounds(width, height, true);
        Bounds off = bounds(width, height, false);
        boolean mainHover = inside(mouseX, mouseY, main);
        boolean offHover = inside(mouseX, mouseY, off);
        if (mainHover || dragging == 1) outline(context, main, 0xFFE0A6FF);
        if (offHover || dragging == 2) outline(context, off, 0xFF75E8FF);
        Bounds fps = hudBounds(width, true);
        Bounds coords = hudBounds(width, false);
        if (inside(mouseX, mouseY, fps) || dragging == 3) outline(context, fps, 0xFFB36BFF);
        if (inside(mouseX, mouseY, coords) || dragging == 4) outline(context, coords, 0xFFB36BFF);
        context.drawText(client.textRenderer,
                Text.literal("PLUM HUD EDITOR  •  перетащи элемент  •  колесо — размер"),
                8, height - 38, 0xFFE0A6FF, true);
    }

    public static float translateX(boolean mainHand) {
        return (mainHand ? PlumPackFeatures.mainHandX : PlumPackFeatures.offHandX) * 0.0015F;
    }

    public static float translateY(boolean mainHand) {
        return -(mainHand ? PlumPackFeatures.mainHandY : PlumPackFeatures.offHandY) * 0.0015F;
    }

    public static float scale(boolean mainHand) {
        return mainHand ? PlumPackFeatures.mainHandScale : PlumPackFeatures.offHandScale;
    }

    private static float clampScreen(float value) {
        return Math.max(-3000.0F, Math.min(3000.0F, value));
    }

    private static Bounds hudBounds(int width, boolean fps) {
        MinecraftClient client = MinecraftClient.getInstance();
        float x = fps ? PlumPackFeatures.fpsHudX : PlumPackFeatures.coordinatesHudX;
        float y = fps ? PlumPackFeatures.fpsHudY : PlumPackFeatures.coordinatesHudY;
        float scale = fps ? PlumPackFeatures.fpsHudScale : PlumPackFeatures.coordinatesHudScale;
        String label;
        if (fps) {
            label = "FPS  " + client.getCurrentFps();
        } else if (client.player != null) {
            label = String.format(java.util.Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
        } else {
            label = "XYZ  0.0  0.0  0.0";
        }
        float w = (client.textRenderer.getWidth(label) + 16) * scale;
        float h = 18 * scale;
        return new Bounds(x, y, x + w, y + h);
    }

    private static float clampOffset(float value) {
        return Math.max(-1200.0F, Math.min(1200.0F, value));
    }

    private static float clampScale(float value) {
        return Math.max(0.35F, Math.min(2.5F, value));
    }

    private static Bounds bounds(int width, int height, boolean main) {
        float scale = scale(main);
        float offsetX = main ? PlumPackFeatures.mainHandX : PlumPackFeatures.offHandX;
        float offsetY = main ? PlumPackFeatures.mainHandY : PlumPackFeatures.offHandY;
        float centerX = (main ? width * 0.82F : width * 0.18F) + offsetX;
        float centerY = height * 0.79F + offsetY;
        float halfW = width * 0.17F * scale;
        float halfH = height * 0.17F * scale;
        return new Bounds(centerX - halfW, centerY - halfH, centerX + halfW, centerY + halfH);
    }

    private static boolean inside(double x, double y, Bounds b) {
        return x >= b.left && x <= b.right && y >= b.top && y <= b.bottom;
    }

    private static void outline(DrawContext c, Bounds b, int color) {
        int l = (int) b.left, t = (int) b.top, r = (int) b.right, bottom = (int) b.bottom;
        c.fill(l, t, r, t + 1, color);
        c.fill(l, bottom - 1, r, bottom, color);
        c.fill(l, t, l + 1, bottom, color);
        c.fill(r - 1, t, r, bottom, color);
    }

    private record Bounds(float left, float top, float right, float bottom) {}
}
