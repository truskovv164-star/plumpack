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
    public static double aspectRatio = 1.78;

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

        net.minecraft.util.math.Vec3d camera = client.gameRenderer.getCamera().getPos();
        net.minecraft.client.util.math.MatrixStack matrices = context.matrices();
        net.minecraft.client.render.VertexConsumerProvider consumers = context.consumers();
        int rgb = hitboxColor & 0xFFFFFF;
        float red = ((rgb >> 16) & 255) / 255.0F;
        float green = ((rgb >> 8) & 255) / 255.0F;
        float blue = (rgb & 255) / 255.0F;

        matrices.push();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        for (Entity entity : client.world.getEntities()) {
            if (entity == client.player || !entity.isAlive()
                    || entity.squaredDistanceTo(camera) > 64.0 * 64.0) continue;
            net.minecraft.util.math.Box box = entity.getBoundingBox();
            if (hitboxFillAlpha > 0.0F) {
                net.minecraft.client.render.WorldRenderer.renderFilledBox(
                        matrices, consumers.getBuffer(net.minecraft.client.render.RenderLayer.getDebugFilledBox()),
                        box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
                        red, green, blue, Math.max(0.0F, Math.min(1.0F, hitboxFillAlpha)));
            }
            net.minecraft.client.render.WorldRenderer.drawBox(
                    matrices, consumers.getBuffer(net.minecraft.client.render.RenderLayer.getLines()),
                    box, red, green, blue, 0.95F);
        }
        matrices.pop();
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

        int x = 8;
        int y = 8;
        if (fpsHud) {
            panel(context, x, y, "FPS  " + client.getCurrentFps(), 0xFFB36BFF);
            y += 22;
        }
        if (coordinates) {
            String coords = String.format(java.util.Locale.ROOT, "XYZ  %.1f  %.1f  %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ());
            panel(context, x, y, coords, 0xFFB36BFF);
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

    private static void panel(DrawContext c, int x, int y, String value, int accent) {
        MinecraftClient client = MinecraftClient.getInstance();
        int w = client.textRenderer.getWidth(value) + 16;
        c.fill(x, y, x + w, y + 18, 0xB0101018);
        c.fill(x, y, x + 2, y + 18, accent);
        c.drawText(client.textRenderer, Text.literal(value), x + 7, y + 5, 0xFFF4F0FA, true);
    }
}
