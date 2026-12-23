package dev.plumpack.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticlesMode;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/** Lightweight client-side feature state and HUD renderer. */
public final class PlumPackFeatures {
    public static boolean optimizer;
    public static boolean fpsBoost;
    public static boolean targetEsp = true;
    public static boolean purpleSky;
    public static boolean coordinates = true;
    public static boolean fpsHud = true;
    public static double aspectRatio = 1.78;

    private static float targetAlpha;
    private static long lastFrame;
    private static ParticlesMode previousParticles;
    private static boolean performanceApplied;

    private PlumPackFeatures() {}

    public static void initialize() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> renderHud(context));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options == null) return;
            boolean performanceMode = optimizer || fpsBoost;
            if (performanceMode && !performanceApplied) {
                previousParticles = client.options.getParticles().getValue();
                client.options.getParticles().setValue(ParticlesMode.MINIMAL);
                performanceApplied = true;
            } else if (!performanceMode && performanceApplied) {
                if (previousParticles != null) client.options.getParticles().setValue(previousParticles);
                previousParticles = null;
                performanceApplied = false;
            }
        });
    }

    private static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        int x = 8;
        int y = 8;
        if (fpsHud) {
            String fps = "FPS  " + client.getCurrentFps();
            panel(context, x, y, fps, 0xFFB36BFF);
            y += 22;
        }
        if (coordinates) {
            String coords = String.format(java.util.Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
            panel(context, x, y, coords, 0xFFB36BFF);
        }

        Entity target = null;
        HitResult hit = client.crosshairTarget;
        if (hit instanceof EntityHitResult entityHit && hit.getType() == HitResult.Type.ENTITY) {
            target = entityHit.getEntity();
        }
        float wanted = targetEsp && target instanceof PlayerEntity ? 1.0F : 0.0F;
        long now = System.nanoTime();
        float dt = lastFrame == 0 ? 0.016F : Math.min(0.05F, (now - lastFrame) / 1_000_000_000.0F);
        lastFrame = now;
        targetAlpha += (wanted - targetAlpha) * Math.min(1.0F, dt * 12.0F);

        if (targetAlpha > 0.02F && target instanceof PlayerEntity player) {
            int alpha = Math.max(0, Math.min(255, (int) (targetAlpha * 255)));
            int color = (alpha << 24) | 0x00B36BFF;
            String name = player.getName().getString();
            String health = String.format(java.util.Locale.ROOT, "HP %.1f / %.1f",
                    player.getHealth(), player.getMaxHealth());
            int w = Math.max(client.textRenderer.getWidth(name), client.textRenderer.getWidth(health)) + 22;
            int px = (client.getWindow().getScaledWidth() - w) / 2;
            int py = client.getWindow().getScaledHeight() / 2 + 34;
            context.fill(px, py, px + w, py + 38, 0xB0101018);
            context.fill(px, py, px + 2, py + 38, color);
            context.drawText(client.textRenderer, Text.literal(name), px + 9, py + 7, 0xFFFFFFFF, true);
            context.drawText(client.textRenderer, Text.literal(health), px + 9, py + 21, 0xFFCEB5FF, true);
            int barW = w - 18;
            context.fill(px + 9, py + 32, px + 9 + barW, py + 35, 0xFF38313F);
            float ratio = Math.max(0, Math.min(1, player.getHealth() / Math.max(1, player.getMaxHealth())));
            context.fill(px + 9, py + 32, px + 9 + (int)(barW * ratio), py + 35, color);
        }
    }

    private static void panel(DrawContext c, int x, int y, String value, int accent) {
        MinecraftClient client = MinecraftClient.getInstance();
        int w = client.textRenderer.getWidth(value) + 16;
        c.fill(x, y, x + w, y + 18, 0xB0101018);
        c.fill(x, y, x + 2, y + 18, accent);
        c.drawText(client.textRenderer, Text.literal(value), x + 7, y + 5, 0xFFF4F0FA, true);
    }
}
