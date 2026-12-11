package com.example.pvpclient.mixin;

import com.example.pvpclient.PvPClient;
import com.example.pvpclient.config.ModConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Unique
    private float pvpclient$zoomProgress = 0.0f;

    @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
    private void pvpclient$toggleTotemAnimation(ItemStack stack, CallbackInfo ci) {
        if (!ModConfig.INSTANCE.showTotemAnimation) {
            ci.cancel();
        }
    }

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true, require = 0)
    private void pvpclient$noHurtCam(PoseStack poseStack, float partialTicks, CallbackInfo ci) {
        if (ModConfig.INSTANCE.noHurtCam) {
            ci.cancel();
        }
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void pvpclient$zoomFov(Camera camera, float partialTicks, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
        float target = PvPClient.isZooming() ? 1.0f : 0.0f;
        pvpclient$zoomProgress += (target - pvpclient$zoomProgress) * 0.25f;
        if (pvpclient$zoomProgress > 0.005f) {
            float baseFov = cir.getReturnValue();
            float zoomedFov = baseFov * 0.28f;
            cir.setReturnValue(baseFov + (zoomedFov - baseFov) * pvpclient$zoomProgress);
        }
    }
}
