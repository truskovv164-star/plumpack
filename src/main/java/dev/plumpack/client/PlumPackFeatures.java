package dev.plumpack.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public final class PlumPackFeatures {
    public static boolean optimizer;
    public static boolean fpsBoost;
    public static boolean targetEsp = true;
    /** RGB color used by the target's vanilla outline pass. */
    public static int targetEspColor = 0xB36BFF;
    public static boolean hitboxes;
    public static int hitboxColor = 0x35D9FF;
    public static float hitboxFillAlpha = 0.18F;
    public static boolean purpleSky;
    public static boolean coordinates = true;
    public static boolean fpsHud = true;
    public static double aspectRatio = 4.0 / 3.0;

    // First-person hand/item editor offsets in screen pixels and independent scales.
    public static float mainHandX;
    public static float mainHandY;
    public static float mainHandScale = 1.0F;
    public static float offHandX;
    public static float offHandY;
    public static float offHandScale = 1.0F;

    // HUD element positions are top-left screen coordinates; each has its own scale.
    public static float fpsHudX = 8.0F;
    public static float fpsHudY = 8.0F;
    public static float fpsHudScale = 1.0F;
    public static float coordinatesHudX = 8.0F;
    public static float coordinatesHudY = 30.0F;
    public static float coordinatesHudScale = 1.0F;

    private static float targetAlpha;
    private static long lastFrame;
    private static PlayerEntity outlinedTarget;
    private static boolean targetWasAlreadyGlowing;
    private static ParticlesMode originalParticles;
    private static CloudRenderMode originalClouds;
    private static Boolean originalEntityShadows;
    private static boolean performanceSnapshot;

    private PlumPackFeatures() {}

    public static void initialize() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> renderHud(context));
        net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AFTER_ENTITIES.register(PlumPackFeatures::renderHitboxes);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            updatePerformance(client);
            updateTargetOutline(client);
        });
    }


    private static void renderHitboxes(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!hitboxes || client.world == null || client.player == null) return;

        int rgb = hitboxColor & 0xFFFFFF;
        int alpha = Math.max(0, Math.min(255, Math.round(hitboxFillAlpha * 255.0F)));
        int fill = (alpha << 24) | rgb;
        net.minecraft.client.render.DrawStyle style =
                net.minecraft.client.render.DrawStyle.filledAndStroked(0xFF000000 | rgb, 1.5F, fill);

        for (Entity entity : client.world.getEntities()) {
            if (entity == client.player || !entity.isAlive()
                    || entity.squaredDistanceTo(client.player) > 64.0 * 64.0) continue;
            net.minecraft.world.debug.gizmo.GizmoDrawing.box(entity.getBoundingBox(), style);
        }
    }

    private static void updatePerformance(MinecraftClient client) {
        if (client.options == null) return;
        boolean any = optimizer || fpsBoost;
        if (any && !performanceSnapshot) {
            originalParticles = client.options.getParticles().getValue();
            originalClouds = client.options.getCloudRenderMode().getValue();
            originalEntityShadows = client.options.getEntityShadows().getValue();
            performanceSnapshot = true;
        }
        if (!performanceSnapshot) return;

        client.options.getParticles().setValue(any ? ParticlesMode.MINIMAL : originalParticles);
        client.options.getCloudRenderMode().setValue(optimizer ? CloudRenderMode.OFF : originalClouds);
        client.options.getEntityShadows().setValue(fpsBoost ? false : originalEntityShadows);

        if (!any) {
            originalParticles = null;
            originalClouds = null;
            originalEntityShadows = null;
            performanceSnapshot = false;
        }
    }

    private static void updateTargetOutline(MinecraftClient client) {
        PlayerEntity next = null;
        if (targetEsp && client.player != null && client.crosshairTarget instanceof EntityHitResult hit
                && hit.getType() == HitResult.Type.ENTITY
                && hit.getEntity() instanceof PlayerEntity player && player != client.player) {
            next = player;
        }

        if (outlinedTarget != next) {
            if (outlinedTarget != null && !targetWasAlreadyGlowing) {
                outlinedTarget.setGlowing(false);
            }
            outlinedTarget = next;
            if (outlinedTarget != null) {
                targetWasAlreadyGlowing = outlinedTarget.isGlowing();
                if (!targetWasAlreadyGlowing) outlinedTarget.setGlowing(true);
            }
        }
    }

    private static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        if (fpsHud) {
            panel(context, (int) fpsHudX, (int) fpsHudY,
                    "FPS  " + client.getCurrentFps(), 0xFFB36BFF, fpsHudScale);
        }
        if (coordinates) {
            String coords = String.format(java.util.Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
            panel(context, (int) coordinatesHudX, (int) coordinatesHudY,
                    coords, 0xFFB36BFF, coordinatesHudScale);
        }

        Entity target = client.crosshairTarget instanceof EntityHitResult hit
                && hit.getType() == HitResult.Type.ENTITY ? hit.getEntity() : null;
        float wanted = targetEsp && target instanceof PlayerEntity && target != client.player ? 1.0F : 0.0F;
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

    private static void panel(DrawContext c, int x, int y, String value, int accent, float scale) {
        MinecraftClient client = MinecraftClient.getInstance();
        int w = client.textRenderer.getWidth(value) + 16;
        var matrices = c.getMatrices();
        matrices.pushMatrix();
        matrices.translate(x, y);
        matrices.scale(scale, scale);
        c.fill(0, 0, w, 18, 0xB0101018);
        c.fill(0, 0, 2, 18, accent);
        c.drawText(client.textRenderer, Text.literal(value), 7, 5, 0xFFF4F0FA, true);
        matrices.popMatrix();
    }
}
