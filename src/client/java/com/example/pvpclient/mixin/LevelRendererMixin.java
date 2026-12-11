package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeatherEffectRenderer.class)
public class LevelRendererMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void pvpclient$noRainRender(CallbackInfo ci) {
        if (ModConfig.INSTANCE.noRain) {
            ci.cancel();
        }
    }

    @Inject(method = "tickRainParticles", at = @At("HEAD"), cancellable = true, require = 0)
    private void pvpclient$noRainParticles(CallbackInfo ci) {
        if (ModConfig.INSTANCE.noRain) {
            ci.cancel();
        }
    }
}
