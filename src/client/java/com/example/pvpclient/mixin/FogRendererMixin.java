package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"), cancellable = true, require = 0)
    private void pvpclient$removeFog(Camera camera, int renderDistance, DeltaTracker deltaTracker, float darkenWorldAmount, ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        if (ModConfig.INSTANCE.removeFog) {
            FogData fog = cir.getReturnValue();
            if (fog != null) {
                fog.environmentalStart = 1000000.0f;
                fog.environmentalEnd = 1000000.0f;
                fog.renderDistanceStart = 1000000.0f;
                fog.renderDistanceEnd = 1000000.0f;
                fog.skyEnd = 1000000.0f;
                fog.cloudEnd = 1000000.0f;
            }
        }
    }
}
