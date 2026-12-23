package dev.plumpack.client.mixin;

import dev.plumpack.client.PlumPackFeatures;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies PlumPack's selected RGB color to the vanilla entity-outline pass. */
@Mixin(WorldRenderer.class)
public abstract class TargetOutlineMixin {
    @Inject(method = "getAndUpdateRenderState", at = @At("RETURN"))
    private void plumpack$colorTargetOutline(Entity entity, float tickProgress,
            CallbackInfoReturnable<EntityRenderState> cir) {
        if (!PlumPackFeatures.targetEsp || !(entity instanceof PlayerEntity)) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !(client.crosshairTarget instanceof EntityHitResult hit)
                || hit.getEntity() != entity || entity == client.player) return;

        EntityRenderState state = cir.getReturnValue();
        if (state != null) state.outlineColor = PlumPackFeatures.targetEspColor & 0xFFFFFF;
    }
}
