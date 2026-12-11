package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class UnfocusedFpsMixin {
    @Shadow public abstract boolean isWindowActive();

    @Inject(method = "runTick", at = @At("TAIL"), require = 0)
    private void pvpclient$capUnfocusedFps(boolean renderLevel, CallbackInfo ci) {
        if (ModConfig.INSTANCE.unfocusedFpsCap && !this.isWindowActive()) {
            try {
                Thread.sleep(60L);
            } catch (InterruptedException ignored) {
            }
        }
    }
}
