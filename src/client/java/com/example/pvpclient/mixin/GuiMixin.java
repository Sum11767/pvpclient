package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Shadow @Final private Minecraft minecraft;

    @Unique
    private boolean pvpclient$pushedMatrix = false;

    @Inject(method = "renderCrosshair", at = @At("HEAD"))
    private void pvpclient$crosshairStart(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        float scale = ModConfig.INSTANCE.crosshairScale;
        if (scale != 1.0f) {
            graphics.pose().pushMatrix();
            float cx = graphics.guiWidth() / 2.0f;
            float cy = graphics.guiHeight() / 2.0f;
            graphics.pose().translate(cx, cy);
            graphics.pose().scale(scale, scale);
            graphics.pose().translate(-cx, -cy);
            pvpclient$pushedMatrix = true;
        } else {
            pvpclient$pushedMatrix = false;
        }
    }

    @Inject(method = "renderCrosshair", at = @At("RETURN"))
    private void pvpclient$crosshairEnd(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (pvpclient$pushedMatrix) {
            graphics.pose().popMatrix();
            pvpclient$pushedMatrix = false;
        }

        // Turn crosshair red when crosshairPickEntity confirms a Player hitbox is within attack range
        if (ModConfig.INSTANCE.targetCrosshair
                && this.minecraft.crosshairPickEntity instanceof Player target
                && target != this.minecraft.player
                && target.isAlive()) {
            int cx = graphics.guiWidth() / 2;
            int cy = graphics.guiHeight() / 2;
            int red = 0xFFFF2222;
            int darkOutline = 0xAA000000;
            // Crisp red crosshair overlay over center reticle
            graphics.fill(cx - 5, cy - 1, cx + 6, cy + 2, darkOutline);
            graphics.fill(cx - 1, cy - 5, cx + 2, cy + 6, darkOutline);
            graphics.fill(cx - 4, cy, cx + 5, cy + 1, red);
            graphics.fill(cx, cy - 4, cx + 1, cy + 5, red);
        }
    }
}
