package dev.plumpack.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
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
    public static int hitboxOutlineColor = 0xB36BFF;
    public static float hitboxOutlineWidth = 1.5F;
    public static float hitboxFillAlpha = 0.18F;
    public static boolean purpleSky;
    public static boolean coordinates = true;
    public static boolean fpsHud = true;
    public static double aspectRatio = 4.0 / 3.0;
    public static boolean triggerBot;
    public static boolean freecam;
    public static double freecamX, freecamY, freecamZ;
    public static float freecamYaw, freecamPitch;
    public static boolean freecamInitialized;
    public static int triggerBotDelayMs = 120;
    public static double triggerBotRange = 4.0;
    public static boolean triggerBotCritOnly = true;
    private static long lastTriggerAt;
    public static boolean xray;
    public static boolean xrayDiamond = true, xrayIron = true, xraySpawner = true, xrayChest = true, xrayBarrel = true;
    public static int xrayRange = 24;
    private static final java.util.List<BlockPos> XRAY_MATCHES = new java.util.ArrayList<>();
    private static long lastXrayScanAt;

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
    private static ParticlesMode originalParticles;
    private static CloudRenderMode originalClouds;
    private static Boolean originalEntityShadows;
    private static boolean performanceSnapshot;

    private PlumPackFeatures() {}

    public static void initialize() {
        HudRenderCallback.EVENT.register((context, tickCounter) -> renderHud(context));
        net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AFTER_ENTITIES.register(PlumPackFeatures::renderHitboxes);
        net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AFTER_ENTITIES.register(PlumPackFeatures::renderTargetStars);
        ClientTickEvents.END_CLIENT_TICK.register(PlumPackFeatures::updatePerformance);
        ClientTickEvents.END_CLIENT_TICK.register(PlumPackFeatures::updateUtilityModules);
        net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AFTER_ENTITIES.register(PlumPackFeatures::renderXray);
    }


    private static void renderHitboxes(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!hitboxes || client.world == null || client.player == null) return;

        int rgb = hitboxColor & 0xFFFFFF;
        int alpha = Math.max(0, Math.min(255, Math.round(hitboxFillAlpha * 255.0F)));
        int fill = (alpha << 24) | rgb;
        net.minecraft.client.render.DrawStyle style =
                net.minecraft.client.render.DrawStyle.filledAndStroked(0xFF000000 | (hitboxOutlineColor & 0xFFFFFF), hitboxOutlineWidth, fill);

        for (Entity entity : client.world.getEntities()) {
            if (entity == client.player || !entity.isAlive()
                    || entity.squaredDistanceTo(client.player) > 64.0 * 64.0) continue;
            net.minecraft.world.debug.gizmo.GizmoDrawing.box(entity.getBoundingBox(), style).ignoreOcclusion();
        }
    }

    private static void updateUtilityModules(MinecraftClient client) {
        updateFreecam(client);
        if (client.player == null || client.world == null || client.interactionManager == null) return;
        if (triggerBot && client.crosshairTarget instanceof EntityHitResult hit) {
            Entity target = hit.getEntity();
            long now = System.currentTimeMillis();
            boolean criticalWindow = !triggerBotCritOnly || (!client.player.isOnGround()
                    && client.player.fallDistance > 0.0F
                    && client.player.getVelocity().y < 0.0
                    && !client.player.isTouchingWater()
                    && !client.player.isInLava()
                    && !client.player.isClimbing()
                    && !client.player.hasVehicle()
                    && !client.player.isSprinting());
            boolean delayReady = triggerBotCritOnly || now - lastTriggerAt >= triggerBotDelayMs;
            if (target instanceof LivingEntity living && target != client.player && living.isAlive()
                    && client.player.distanceTo(target) <= triggerBotRange
                    && !client.player.isUsingItem()
                    && client.player.getAttackCooldownProgress(0.0F) >= 1.0F
                    && criticalWindow && delayReady) {
                client.interactionManager.attackEntity(client.player, target);
                client.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                lastTriggerAt = now;
            }
        }
        if (xray) {
            long now = System.currentTimeMillis();
            if (now - lastXrayScanAt >= 1000L) {
                lastXrayScanAt = now; XRAY_MATCHES.clear();
                int r = Math.max(4, Math.min(48, xrayRange)); BlockPos center = client.player.getBlockPos(); BlockPos.Mutable pos = new BlockPos.Mutable();
                for (int x=-r;x<=r;x++) for (int y=-r;y<=r;y++) for (int z=-r;z<=r;z++) {
                    if (x*x+y*y+z*z > r*r) continue; pos.set(center.getX()+x,center.getY()+y,center.getZ()+z);
                    var block = client.world.getBlockState(pos).getBlock();
                    boolean match = (xrayDiamond && (block==Blocks.DIAMOND_ORE || block==Blocks.DEEPSLATE_DIAMOND_ORE)) || (xrayIron && (block==Blocks.IRON_ORE || block==Blocks.DEEPSLATE_IRON_ORE)) || (xraySpawner && block==Blocks.SPAWNER) || (xrayChest && (block==Blocks.CHEST || block==Blocks.TRAPPED_CHEST)) || (xrayBarrel && block==Blocks.BARREL);
                    if (match) XRAY_MATCHES.add(pos.toImmutable());
                }
            }
        } else XRAY_MATCHES.clear();
    }

    private static void updateFreecam(MinecraftClient client) {
        if (!freecam || client.player == null || client.world == null) {
            freecamInitialized = false;
            return;
        }
        if (!freecamInitialized) {
            Vec3d start = client.player.getEyePos();
            freecamX = start.x; freecamY = start.y; freecamZ = start.z;
            freecamYaw = client.player.getYaw(); freecamPitch = client.player.getPitch();
            freecamInitialized = true;
        }
        double speed = client.options.sprintKey.isPressed() ? 0.9 : 0.35;
        double yaw = Math.toRadians(freecamYaw);
        double forward = (client.options.forwardKey.isPressed() ? 1 : 0) - (client.options.backKey.isPressed() ? 1 : 0);
        double strafe = (client.options.rightKey.isPressed() ? 1 : 0) - (client.options.leftKey.isPressed() ? 1 : 0);
        double vertical = (client.options.jumpKey.isPressed() ? 1 : 0) - (client.options.sneakKey.isPressed() ? 1 : 0);
        double length = Math.sqrt(forward*forward + strafe*strafe);
        if (length > 0) { forward /= length; strafe /= length; }
        freecamX += (-Math.sin(yaw) * forward + Math.cos(yaw) * strafe) * speed;
        freecamZ += ( Math.cos(yaw) * forward + Math.sin(yaw) * strafe) * speed;
        freecamY += vertical * speed;
        client.player.setVelocity(Vec3d.ZERO);
    }

    private static void renderXray(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance(); if (!xray || client.world == null || client.player == null) return;
        var style = net.minecraft.client.render.DrawStyle.filledAndStroked(0xCCB36BFF, 1.5F, 0x2635D9FF);
        for (BlockPos pos : XRAY_MATCHES) net.minecraft.world.debug.gizmo.GizmoDrawing.box(new Box(pos), style).ignoreOcclusion();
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

    /**
     * Renders a field of tiny animated points over all six faces of the selected
     * entity's actual bounding box. Unlike vanilla glowing, this is a dotted,
     * spatial effect and does not modify the entity's glowing state.
     */
    private static void renderTargetStars(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!targetEsp || client.world == null || client.player == null
                || !(client.crosshairTarget instanceof EntityHitResult hit)) return;

        Entity target = hit.getEntity();
        if (!(target instanceof LivingEntity) || target == client.player || !target.isAlive()
                || target.squaredDistanceTo(client.player) > 64.0 * 64.0) return;

        Box box = target.getBoundingBox().expand(0.025);
        double spacing = 0.22;
        long now = System.nanoTime();
        double phase = now / 420_000_000.0;
        int base = targetEspColor & 0xFFFFFF;

        // A two-dimensional lattice is generated independently on each of
        // the six faces, so the particles cover the complete hitbox surface.
        for (int face = 0; face < 6; face++) {
            double uSpan = (face == 2 || face == 3)
                    ? box.maxZ - box.minZ : box.maxX - box.minX;
            double vSpan = (face == 4 || face == 5)
                    ? box.maxZ - box.minZ : box.maxY - box.minY;
            int uCount = Math.max(2, (int)Math.ceil(uSpan / spacing));
            int vCount = Math.max(2, (int)Math.ceil(vSpan / spacing));

            for (int u = 0; u <= uCount; u++) {
                for (int v = 0; v <= vCount; v++) {
                    double fu = u / (double)uCount;
                    double fv = v / (double)vCount;
                    double seed = u * 12.9898 + v * 78.233 + face * 37.719;
                    double a = Math.max(0.0, Math.min(1.0, fu + Math.sin(seed) * 0.018));
                    double b = Math.max(0.0, Math.min(1.0, fv + Math.cos(seed * 1.37) * 0.018));
                    double x;
                    double y;
                    double z;

                    switch (face) {
                        case 0 -> { x = box.minX + (box.maxX - box.minX) * a; y = box.minY + (box.maxY - box.minY) * b; z = box.minZ; }
                        case 1 -> { x = box.minX + (box.maxX - box.minX) * a; y = box.minY + (box.maxY - box.minY) * b; z = box.maxZ; }
                        case 2 -> { x = box.minX; y = box.minY + (box.maxY - box.minY) * b; z = box.minZ + (box.maxZ - box.minZ) * a; }
                        case 3 -> { x = box.maxX; y = box.minY + (box.maxY - box.minY) * b; z = box.minZ + (box.maxZ - box.minZ) * a; }
                        case 4 -> { x = box.minX + (box.maxX - box.minX) * a; y = box.minY; z = box.minZ + (box.maxZ - box.minZ) * b; }
                        default -> { x = box.minX + (box.maxX - box.minX) * a; y = box.maxY; z = box.minZ + (box.maxZ - box.minZ) * b; }
                    }

                    double twinkle = 0.62 + 0.38 * Math.sin(phase + seed * 0.11);
                    int alpha = Math.max(90, Math.min(255, (int)(235 * twinkle)));
                    int color = (alpha << 24) | base;
                    float size = (float)(0.035 + 0.018 * (0.5 + 0.5 * Math.sin(phase * 1.4 + seed)));
                    net.minecraft.world.debug.gizmo.GizmoDrawing.point(new Vec3d(x, y, z), color, size);
                }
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
