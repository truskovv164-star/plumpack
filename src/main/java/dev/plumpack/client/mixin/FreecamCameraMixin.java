package dev.plumpack.client.mixin;

import dev.plumpack.client.PlumPackFeatures;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class FreecamCameraMixin {
    @Shadow protected abstract void setPos(double x, double y, double z);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("TAIL"))
    private void plumpack$moveFreecam(net.minecraft.world.World area, net.minecraft.entity.Entity focusedEntity,
                                      boolean thirdPerson, boolean inverseView, float tickProgress, CallbackInfo ci) {
        if (PlumPackFeatures.freecam && PlumPackFeatures.freecamInitialized) {
            setPos(PlumPackFeatures.freecamX, PlumPackFeatures.freecamY, PlumPackFeatures.freecamZ);
            setRotation(PlumPackFeatures.freecamYaw, PlumPackFeatures.freecamPitch);
        } else if (PlumPackFeatures.freelook) {
            setRotation(PlumPackFeatures.freelookYaw, PlumPackFeatures.freelookPitch);
        }
    }
}
