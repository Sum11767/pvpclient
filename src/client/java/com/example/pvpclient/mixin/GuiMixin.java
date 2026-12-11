package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"))
    private void pvpclient$crosshairScaleStart(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        float scale = ModConfig.INSTANCE.crosshairScale;
        if (scale != 1.0f) {
            graphics.pose().pushMatrix();
            float cx = graphics.guiWidth() / 2.0f;
            float cy = graphics.guiHeight() / 2.0f;
            graphics.pose().translate(cx, cy);
            graphics.pose().scale(scale, scale);
            graphics.pose().translate(-cx, -cy);
        }
    }

    @Inject(method = "renderCrosshair", at = @At("RETURN"))
    private void pvpclient$crosshairScaleEnd(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (ModConfig.INSTANCE.crosshairScale != 1.0f) {
            graphics.pose().popMatrix();
        }
    }
}
