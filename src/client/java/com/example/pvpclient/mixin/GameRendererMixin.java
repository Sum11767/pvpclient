package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "displayItemActivation", at = @At("HEAD"), cancellable = true)
    private void pvpclient$toggleTotemAnimation(ItemStack stack, CallbackInfo ci) {
        if (!ModConfig.INSTANCE.showTotemAnimation) {
            ci.cancel();
        }
    }
}
