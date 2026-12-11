package com.example.pvpclient.mixin;

import com.example.pvpclient.PvPExtraFeatures;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class FreelookTurnMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true, require = 0)
    private void pvpclient$interceptTurn(double yawDelta, double pitchDelta, CallbackInfo ci) {
        if (PvPExtraFeatures.freelookActive && (Object) this == net.minecraft.client.Minecraft.getInstance().player) {
            PvPExtraFeatures.freelookYaw += (float) (yawDelta * 0.15);
            PvPExtraFeatures.freelookPitch = Math.max(-90.0f, Math.min(90.0f, PvPExtraFeatures.freelookPitch + (float) (pitchDelta * 0.15)));
            ci.cancel();
        }
    }
}
