package com.example.pvpclient.mixin;

import com.example.pvpclient.PvPExtraFeatures;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class FreelookCameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "setRotation", at = @At("TAIL"), require = 0)
    private void pvpclient$applyFreelook(float yaw, float pitch, CallbackInfo ci) {
        if (PvPExtraFeatures.freelookActive && !PvPExtraFeatures.applyingFreelook) {
            PvPExtraFeatures.applyingFreelook = true;
            this.setRotation(PvPExtraFeatures.freelookYaw, PvPExtraFeatures.freelookPitch);
            PvPExtraFeatures.applyingFreelook = false;
        }
    }
}
