package dev.plumpack.client.mixin;

import dev.plumpack.client.PlumPackFeatures;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class FreecamPlayerMixin {
    @Inject(method = "tickMovement", at = @At("HEAD"), cancellable = true)
    private void plumpack$freezePlayer(CallbackInfo ci) {
        if (!PlumPackFeatures.freecam) return;
        ClientPlayerEntity player = (ClientPlayerEntity) (Object) this;
        player.setVelocity(Vec3d.ZERO);
        ci.cancel();
    }
}
