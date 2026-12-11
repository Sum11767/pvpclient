package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightTexture.class)
public class LightmapTextureManagerMixin {
    @Unique
    private static final OptionInstance<Double> PVPCLIENT_MAX_GAMMA = new OptionInstance<>(
            "options.gamma",
            OptionInstance.noTooltip(),
            (caption, value) -> caption,
            OptionInstance.UnitDouble.INSTANCE,
            15.0,
            value -> {}
    );

    @Inject(method = "getBrightness", at = @At("HEAD"), cancellable = true)
    private static void pvpclient$fullbright(DimensionType type, int lightLevel, CallbackInfoReturnable<Float> cir) {
        if (ModConfig.INSTANCE.fullbright) {
            cir.setReturnValue(1.0f);
        }
    }

    @Redirect(
            method = "updateLightTexture",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;gamma()Lnet/minecraft/client/OptionInstance;"),
            require = 0
    )
    private OptionInstance<Double> pvpclient$fullbrightGamma(Options options) {
        return ModConfig.INSTANCE.fullbright ? PVPCLIENT_MAX_GAMMA : options.gamma();
    }
}
