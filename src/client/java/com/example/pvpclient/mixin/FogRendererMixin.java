package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("HEAD"), cancellable = true, require = 0)
    private void pvpclient$removeFog(Camera camera, int renderDistance, boolean thickFog, DeltaTracker deltaTracker, float darkenWorldAmount, ClientLevel level, CallbackInfoReturnable<Vector4f> cir) {
        if (ModConfig.INSTANCE.removeFog) {
            cir.setReturnValue(new Vector4f(0.0f, 0.0f, 0.0f, 0.0f));
        }
    }
}
