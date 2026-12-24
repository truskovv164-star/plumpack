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
    public static boolean aspectRatioEnabled;
    public static double aspectRatio = 4.0 / 3.0;
    public static boolean triggerBot;
    public static boolean freecam;
    public static double freecamX, freecamY, freecamZ;
    public static float freecamYaw, freecamPitch;
    public static boolean freecamInitialized;
    public static boolean freelook;
    public static boolean freelookHoldMode = true;
    public static float freelookYaw, freelookPitch;
    public static boolean autoSprint;
    public static int triggerBotDelayMs = 120;
    public static double triggerBotRange = 4.0;
    public static boolean triggerBotCritOnly = true;
    public static boolean triggerBotWhileSprinting = true;
    private static long lastTriggerAt;
    public static boolean xray;
    public static boolean xrayDiamond = true, xrayIron = true, xraySpawner = true, xrayChest = true, xrayBarrel = true;
    public static int xrayRange = 24;
    private static final java.util.List<BlockPos> XRAY_MATCHES = new java.util.ArrayList<>();
    private static long lastXrayScanAt;

    // Extra visual modules and their persistent settings.
    public static boolean arrayList = true;
    public static float arrayListX = -1.0F, arrayListY = 8.0F, arrayListScale = 1.0F;
    public static boolean chinaHat, particles, blockOverlay, customCrosshair, itemPhysic;
    public static boolean hitColor, fullbright, worldParticle, hitBubble, jumpCircles, hitParticles;
    public static boolean clientSounds = true;
    /** 0 = Skin (base player skin), 1 = Full (base model plus feature layers such as armor). */
    public static int hitColorMode = 0;
    public static int hitColorRgb = 0x55FF55, crosshairPreset, worldParticleStyle, hitParticleStyle, targetEspAnimation;
    public static float hitColorAlpha = 0.65F;
    public static int worldParticleAmount = 3;
    private static double savedGamma = -1.0;
    private static boolean wasOnGround;
    private static Vec3d lastJumpPosition = Vec3d.ZERO;
    private static long jumpStartedAt;
    private static final java.util.List<WorldCubeParticle> WORLD_CUBES = new java.util.ArrayList<>();
    private static long lastWorldCubeSpawnAt;
    private static final class WorldCubeParticle {
        Vec3d position;
        final double velocityX, velocityY, velocityZ;
        final long bornAt;
        final float size;
        WorldCubeParticle(Vec3d position, double velocityX, double velocityY, double velocityZ, long bornAt, float size) {
            this.position = position;
            this.velocityX = velocityX;
            this.velocityY = velocityY;
            this.velocityZ = velocityZ;
            this.bornAt = bornAt;
            this.size = size;
        }
    }
    private static final java.util.Map<java.util.UUID, Integer> lastHurtTimes = new java.util.HashMap<>();
    private static final java.util.Map<java.util.UUID, Long> hitEffectTimes = new java.util.HashMap<>();
    private static boolean arrayListDragging;
    private static double arrayListDragOffsetX, arrayListDragOffsetY;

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
        ClientTickEvents.END_CLIENT_TICK.register(PlumPackFeatures::updateRequestedModules);
        net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AFTER_ENTITIES.register(PlumPackFeatures::renderXray);
        net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AFTER_ENTITIES.register(PlumPackFeatures::renderRequestedWorldModules);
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
        if (autoSprint && client.player != null && client.world != null) {
            boolean canSprint = client.options.forwardKey.isPressed()
                    && !client.options.sneakKey.isPressed()
                    && !client.player.isUsingItem()
                    && !client.player.isTouchingWater()
                    && !client.player.isInLava()
                    && !client.player.hasVehicle()
                    && client.player.getHungerManager().getFoodLevel() > 6;
            client.player.setSprinting(canSprint);
        }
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
                    && (!client.player.isSprinting() || triggerBotWhileSprinting));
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


    private static void updateRequestedModules(MinecraftClient client) {
        if (client.options == null) return;
        if (fullbright) {
            if (savedGamma < 0.0) savedGamma = client.options.getGamma().getValue();
            client.options.getGamma().setValue(16.0);
        } else if (savedGamma >= 0.0) {
            client.options.getGamma().setValue(savedGamma);
            savedGamma = -1.0;
        }
        if (client.player == null || client.world == null) return;

        if (!client.player.isOnGround() && wasOnGround && client.player.getVelocity().y > 0.0 && jumpCircles) {
            lastJumpPosition = new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ());
            jumpStartedAt = System.nanoTime();
        }
        wasOnGround = client.player.isOnGround();

        if (worldParticle) {
            long now = System.nanoTime();
            if (now - lastWorldCubeSpawnAt >= 90_000_000L) {
                lastWorldCubeSpawnAt = now;
                int count = Math.max(1, Math.min(12, worldParticleAmount));
                for (int i = 0; i < count; i++) {
                    double x = client.player.getX() + (client.world.random.nextDouble() - 0.5) * 16.0;
                    double y = client.player.getY() + 1.0 + client.world.random.nextDouble() * 8.0;
                    double z = client.player.getZ() + (client.world.random.nextDouble() - 0.5) * 16.0;
                    WORLD_CUBES.add(new WorldCubeParticle(new Vec3d(x, y, z),
                            (client.world.random.nextDouble() - 0.5) * 0.012,
                            -0.006 - client.world.random.nextDouble() * 0.008,
                            (client.world.random.nextDouble() - 0.5) * 0.012,
                            now, 0.10F + client.world.random.nextFloat() * 0.09F));
                }
            }
        } else {
            WORLD_CUBES.clear();
        }
        if (particles && client.world.getTime() % 5 == 0) {
            for (int i = 0; i < 2; i++) {
                double x = client.player.getX() + (client.world.random.nextDouble() - 0.5) * 5.0;
                double y = client.player.getY() + client.world.random.nextDouble() * 3.0;
                double z = client.player.getZ() + (client.world.random.nextDouble() - 0.5) * 5.0;
                client.particleManager.addParticle(net.minecraft.particle.ParticleTypes.SNOWFLAKE,
                        x, y, z, 0.0, 0.012, 0.0);
            }
        }

        if (itemPhysic) {
            for (Entity entity : client.world.getEntities()) {
                if (entity instanceof net.minecraft.entity.ItemEntity item && item.isOnGround()) {
                    item.setYaw(item.getYaw() + 1.5F);
                    item.setPitch(82.0F);
                }
            }
        }

        if (hitBubble || hitParticles) {
            for (Entity entity : client.world.getEntities()) {
                if (!(entity instanceof LivingEntity living) || entity == client.player) continue;
                int previous = lastHurtTimes.getOrDefault(entity.getUuid(), 0);
                if (living.hurtTime > previous && living.hurtTime > 0) {
                    hitEffectTimes.put(entity.getUuid(), System.nanoTime());
                    if (hitParticles) {
                        for (int i = 0; i < 10; i++) {
                            double vx = (client.world.random.nextDouble() - 0.5) * 0.22;
                            double vy = client.world.random.nextDouble() * 0.18;
                            double vz = (client.world.random.nextDouble() - 0.5) * 0.22;
                            var effect = switch (Math.floorMod(hitParticleStyle, 5)) {
                        case 1 -> net.minecraft.particle.ParticleTypes.ENCHANT;
                        case 2 -> net.minecraft.particle.ParticleTypes.FLAME;
                        case 3 -> net.minecraft.particle.ParticleTypes.HEART;
                        case 4 -> net.minecraft.particle.ParticleTypes.SNOWFLAKE;
                        default -> net.minecraft.particle.ParticleTypes.CRIT;
                    };
                    client.particleManager.addParticle(effect, entity.getX(), entity.getY() + entity.getHeight() * 0.55,
                                    entity.getZ(), vx, vy, vz);
                        }
                    }
                }
                lastHurtTimes.put(entity.getUuid(), living.hurtTime);
            }
        }
    }

    private static void renderRequestedWorldModules(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;

        if (worldParticle) {
            long now = System.nanoTime();
            WORLD_CUBES.removeIf(cube -> now - cube.bornAt > 4_500_000_000L);
            for (WorldCubeParticle cube : WORLD_CUBES) {
                double age = (now - cube.bornAt) / 1_000_000_000.0;
                Vec3d p = cube.position.add(cube.velocityX * age * 60.0,
                        cube.velocityY * age * 60.0, cube.velocityZ * age * 60.0);
                double half = cube.size * 0.5;
                float fade = (float)Math.max(0.0, Math.min(1.0, Math.min(age / 0.25, (4.5 - age) / 0.8)));
                int fillAlpha = (int)(42 * fade);
                int edgeAlpha = (int)(190 * fade);
                int fill = (fillAlpha << 24) | 0x20FF55;
                int edge = (edgeAlpha << 24) | 0x55FF75;
                var cubeStyle = net.minecraft.client.render.DrawStyle.filledAndStroked(edge, 1.15F, fill);
                net.minecraft.world.debug.gizmo.GizmoDrawing.box(new Box(
                        p.x - half, p.y - half, p.z - half,
                        p.x + half, p.y + half, p.z + half), cubeStyle).ignoreOcclusion();
            }
        }

        if (blockOverlay && client.crosshairTarget instanceof net.minecraft.util.hit.BlockHitResult blockHit
                && client.crosshairTarget.getType() == HitResult.Type.BLOCK) {
            net.minecraft.world.debug.gizmo.GizmoDrawing.box(new Box(blockHit.getBlockPos()),
                    net.minecraft.client.render.DrawStyle.stroked(0xFF55FF55, 2.0F)).ignoreOcclusion();
        }

        if (chinaHat) {
            for (PlayerEntity player : client.world.getPlayers()) {
                if (player.squaredDistanceTo(client.player) > 48.0 * 48.0) continue;
                double y = player.getY() + player.getHeight() + 0.12;
                Vec3d center = new Vec3d(player.getX(), y, player.getZ());
                net.minecraft.world.debug.gizmo.GizmoDrawing.circle(center, 0.48F,
                        net.minecraft.client.render.DrawStyle.stroked(0xDDB36BFF, 1.8F)).ignoreOcclusion();
                Vec3d tip = center.add(0, 0.42, 0);
                for (int i = 0; i < 16; i++) {
                    double a = Math.PI * 2.0 * i / 16.0;
                    Vec3d edge = center.add(Math.cos(a) * 0.48, 0, Math.sin(a) * 0.48);
                    net.minecraft.world.debug.gizmo.GizmoDrawing.line(edge, tip, 0xDDB36BFF, 1.0F).ignoreOcclusion();
                }
            }
        }

        if (jumpCircles && System.nanoTime() - jumpStartedAt < 900_000_000L && jumpStartedAt != 0L) {
            double progress = (System.nanoTime() - jumpStartedAt) / 900_000_000.0;
            float radius = (float)(0.2 + progress * 1.5);
            int alpha = (int)(220 * (1.0 - progress));
            net.minecraft.world.debug.gizmo.GizmoDrawing.circle(lastJumpPosition.add(0, 0.06, 0),
                    radius, net.minecraft.client.render.DrawStyle.stroked((alpha << 24) | 0xB36BFF, 2.0F)).ignoreOcclusion();
        }


        if (hitBubble) {
            long now = System.nanoTime();
            for (var entry : hitEffectTimes.entrySet()) {
                Entity target = client.world.getEntity(entry.getKey());
                if (target == null) continue;
                double progress = (now - entry.getValue()) / 450_000_000.0;
                if (progress < 0 || progress > 1) continue;
                float radius = (float)(0.12 + progress * 0.85);
                int alpha = (int)(230 * (1.0 - progress));
                Vec3d pos = new Vec3d(target.getX(), target.getY() + target.getHeight() * 0.55, target.getZ());
                net.minecraft.world.debug.gizmo.GizmoDrawing.circle(pos, radius,
                        net.minecraft.client.render.DrawStyle.stroked((alpha << 24) | 0xB36BFF, 1.6F)).ignoreOcclusion();
            }
        }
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
     * Target ESP: pulsing horizontal ring at the target's feet, a thin
     * camera-to-target tracer, and a compact name/distance label overhead.
     */
    private static void renderTargetStars(net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!targetEsp || client.world == null || client.player == null
                || !(client.crosshairTarget instanceof EntityHitResult hit)) return;

        Entity target = hit.getEntity();
        if (!(target instanceof LivingEntity) || target == client.player || !target.isAlive()
                || target.squaredDistanceTo(client.player) > 64.0 * 64.0) return;

        long now = System.nanoTime();
        double phase = now / 650_000_000.0;
        double pulse = 0.5 + 0.5 * Math.sin(phase);
        Box box = target.getBoundingBox();
        double radius = Math.max(box.maxX - box.minX, box.maxZ - box.minZ) * 0.5 + 0.22;
        // Float both rings smoothly around the target instead of locking them to the ground.
        double verticalBob = switch (Math.floorMod(targetEspAnimation, 5)) {
            case 2 -> 0.35 + 0.48 * Math.sin(phase * 1.7); // Wave
            case 3 -> 0.20 + 0.08 * Math.sin(phase * 0.5); // Scan
            case 4 -> 0.52 + 0.22 * Math.sin(phase * 2.0); // Soul
            default -> 0.43 + 0.30 * Math.sin(phase * 1.35);
        };
        Vec3d feet = new Vec3d(target.getX(), box.minY + verticalBob, target.getZ());

        int purple = targetEspColor & 0xFFFFFF;
        int pink = 0xFF69C8;
        int outerAlpha = 95 + (int)(70 * pulse);
        int innerAlpha = 155 + (int)(85 * pulse);
        int outerColor = (outerAlpha << 24) | pink;
        int innerColor = (innerAlpha << 24) | purple;

        net.minecraft.client.render.DrawStyle outerStyle =
                net.minecraft.client.render.DrawStyle.stroked(outerColor, 1.15F);
        net.minecraft.client.render.DrawStyle innerStyle =
                net.minecraft.client.render.DrawStyle.stroked(innerColor, 1.8F);
        net.minecraft.world.debug.gizmo.GizmoDrawing.circle(
                feet, (float)(radius + 0.055 + pulse * 0.035), outerStyle).ignoreOcclusion();
        net.minecraft.world.debug.gizmo.GizmoDrawing.circle(
                feet, (float)(radius - 0.015 + pulse * 0.018), innerStyle).ignoreOcclusion();
        if (targetEspAnimation == 1) { // Orbit
            double a = phase * 1.8;
            Vec3d orbit = feet.add(Math.cos(a) * (radius + 0.18), 0.16, Math.sin(a) * (radius + 0.18));
            net.minecraft.world.debug.gizmo.GizmoDrawing.line(orbit, orbit.add(0, 0.22, 0), 0xFFFFB5F5, 2.0F).ignoreOcclusion();
        } else if (targetEspAnimation == 3) { // Scan
            double a = phase * 1.2;
            Vec3d scan = feet.add(Math.cos(a) * radius, 0.02, Math.sin(a) * radius);
            net.minecraft.world.debug.gizmo.GizmoDrawing.line(feet, scan, 0xFFFFB5F5, 1.7F).ignoreOcclusion();
        } else if (targetEspAnimation == 4) { // Soul
            for (int i = 0; i < 4; i++) {
                double a = phase * 1.3 + i * Math.PI / 2.0;
                Vec3d soul = new Vec3d(target.getX() + Math.cos(a) * (radius + 0.14),
                        box.minY + 0.35 + ((phase * 0.45 + i * 0.23) % Math.max(0.7, box.maxY - box.minY)),
                        target.getZ() + Math.sin(a) * (radius + 0.14));
                net.minecraft.world.debug.gizmo.GizmoDrawing.line(soul, soul.add(0, 0.12, 0), 0xDDB36BFF, 1.4F).ignoreOcclusion();
            }
        }

        Vec3d cameraPos = client.gameRenderer.getCamera().getCameraPos();
        Vec3d targetCenter = new Vec3d(target.getX(),
                box.minY + (box.maxY - box.minY) * 0.58, target.getZ());
        net.minecraft.world.debug.gizmo.GizmoDrawing.line(
                cameraPos, targetCenter, (0xB8 << 24) | pink, 1.15F).ignoreOcclusion();

        double distance = Math.sqrt(target.squaredDistanceTo(client.player));
        String label = target.getName().getString() + "  " +
                String.format(java.util.Locale.ROOT, "%.1fm", distance);
        net.minecraft.world.debug.gizmo.GizmoDrawing.entityLabel(
                target, 8, label, 0xFFFFC5F0, 1.0F).ignoreOcclusion();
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

        if (arrayList) {
            long windowHandle = client.getWindow().getHandle();
            try (org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush()) {
                var px = stack.mallocDouble(1);
                var py = stack.mallocDouble(1);
                org.lwjgl.glfw.GLFW.glfwGetCursorPos(windowHandle, px, py);
                double mouseX = px.get(0) * context.getScaledWindowWidth() / Math.max(1.0, client.getWindow().getWidth());
                double mouseY = py.get(0) * context.getScaledWindowHeight() / Math.max(1.0, client.getWindow().getHeight());
                boolean down = org.lwjgl.glfw.GLFW.glfwGetMouseButton(windowHandle, org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
                double right = arrayListX < 0 ? context.getScaledWindowWidth() - 8 : arrayListX;
                if (down && !arrayListDragging && mouseX <= right && mouseX >= right - 150 && mouseY >= arrayListY && mouseY <= arrayListY + 180) {
                    arrayListDragging = true;
                    arrayListDragOffsetX = right - mouseX;
                    arrayListDragOffsetY = arrayListY - mouseY;
                }
                if (!down) arrayListDragging = false;
                if (down && arrayListDragging) {
                    arrayListX = (float)Math.max(80, Math.min(context.getScaledWindowWidth() - 8, mouseX + arrayListDragOffsetX));
                    arrayListY = (float)Math.max(4, Math.min(context.getScaledWindowHeight() - 24, mouseY + arrayListDragOffsetY));
                }
            }
            java.util.List<String> enabled = new java.util.ArrayList<>();
            if (targetEsp) enabled.add("Target ESP");
            if (triggerBot) enabled.add("TriggerBot");
            if (freecam) enabled.add("Freecam");
            if (freelook) enabled.add("Freelook");
            if (autoSprint) enabled.add("AutoSprint");
            if (chinaHat) enabled.add("China Hat");
            if (particles) enabled.add("Particles");
            if (blockOverlay) enabled.add("Block Overlay");
            if (customCrosshair) enabled.add("Crosshair");
            if (itemPhysic) enabled.add("ItemPhysic");
            if (hitColor) enabled.add("HitColor");
            if (fullbright) enabled.add("Fullbright");
            if (worldParticle) enabled.add("WorldParticle");
            if (hitBubble) enabled.add("HitBubble");
            if (jumpCircles) enabled.add("JumpCircles");
            if (hitParticles) enabled.add("HitParticles");
            if (xray) enabled.add("Xray");
            if (optimizer) enabled.add("Optimizer");
            if (fpsBoost) enabled.add("FPS Boost");
            if (purpleSky) enabled.add("Purple Sky");
            if (hitboxes) enabled.add("Hitboxes");
            if (aspectRatioEnabled) enabled.add("Aspect Ratio");
            if (fpsHud) enabled.add("FPS");
            if (coordinates) enabled.add("Coordinates");
            int x = arrayListX < 0 ? context.getScaledWindowWidth() - 8 : (int)arrayListX;
            int y = (int)arrayListY;
            for (String name : enabled) {
                int w = client.textRenderer.getWidth(name) + 12;
                context.fill(x - w, y, x, y + 13, 0xA0100B1C);
                context.fill(x - 2, y, x, y + 13, 0xFFB36BFF);
                context.drawText(client.textRenderer, Text.literal(name), x - w + 5, y + 3, 0xFFF4E9FF, true);
                y += 14;
            }
        }
        if (customCrosshair) renderCustomCrosshair(context);


    }


    private static void renderCustomCrosshair(DrawContext c) {
        MinecraftClient client = MinecraftClient.getInstance();
        int cx = c.getScaledWindowWidth() / 2, cy = c.getScaledWindowHeight() / 2;
        int color = 0xFF55FF55;
        switch (Math.max(0, Math.min(7, crosshairPreset))) {
            case 1 -> { // CS: compact dynamic cross
                c.fill(cx-1,cy-7,cx+1,cy-2,color); c.fill(cx-1,cy+2,cx+1,cy+7,color);
                c.fill(cx-7,cy-1,cx-2,cy+1,color); c.fill(cx+2,cy-1,cx+7,cy+1,color);
            }
            case 2 -> { // Standoff 2
                c.fill(cx-1,cy-8,cx+1,cy-3,color); c.fill(cx-1,cy+3,cx+1,cy+8,color);
                c.fill(cx-8,cy-1,cx-3,cy+1,color); c.fill(cx+3,cy-1,cx+8,cy+1,color);
                c.fill(cx-1,cy-1,cx+1,cy+1,color);
            }
            case 3 -> { // Valorant
                c.fill(cx-1,cy-6,cx+1,cy-2,color); c.fill(cx-1,cy+2,cx+1,cy+6,color);
                c.fill(cx-6,cy-1,cx-2,cy+1,color); c.fill(cx+2,cy-1,cx+6,cy+1,color);
            }
            case 4 -> { // Fortnite
                c.fill(cx-1,cy-9,cx+1,cy-3,color); c.fill(cx-1,cy+3,cx+1,cy+9,color);
                c.fill(cx-9,cy-1,cx-3,cy+1,color); c.fill(cx+3,cy-1,cx+9,cy+1,color);
                c.fill(cx-2,cy-2,cx+2,cy+2,color);
            }
            case 5 -> { // Apex
                c.fill(cx-1,cy-5,cx+1,cy+5,color); c.fill(cx-5,cy-1,cx+5,cy+1,color);
                c.fill(cx-1,cy-1,cx+1,cy+1,0xFFFFFFFF);
            }
            case 6 -> { // Overwatch
                c.fill(cx-1,cy-8,cx+1,cy-3,color); c.fill(cx-1,cy+3,cx+1,cy+8,color);
                c.fill(cx-8,cy-1,cx-3,cy+1,color); c.fill(cx+3,cy-1,cx+8,cy+1,color);
                c.fill(cx-2,cy-2,cx+2,cy+2,0xFFFFFFFF);
            }
            case 7 -> { // Quake
                c.fill(cx-1,cy-4,cx+1,cy+4,color); c.fill(cx-4,cy-1,cx+4,cy+1,color);
            }
            default -> { // Minecraft-inspired
                c.fill(cx-1,cy-7,cx+1,cy-2,color); c.fill(cx-1,cy+2,cx+1,cy+7,color);
                c.fill(cx-7,cy-1,cx-2,cy+1,color); c.fill(cx+2,cy-1,cx+7,cy+1,color);
            }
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
