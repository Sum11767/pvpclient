package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mth.class)
public class MthMixin {
    @Unique
    private static final int PVPCLIENT_TABLE_BITS = 12;
    @Unique
    private static final int PVPCLIENT_TABLE_SIZE = 1 << PVPCLIENT_TABLE_BITS;
    @Unique
    private static final int PVPCLIENT_TABLE_MASK = PVPCLIENT_TABLE_SIZE - 1;
    @Unique
    private static final float PVPCLIENT_RAD_TO_INDEX = PVPCLIENT_TABLE_SIZE / ((float) Math.PI * 2.0f);
    @Unique
    private static final float[] PVPCLIENT_SIN_TABLE = new float[PVPCLIENT_TABLE_SIZE];

    static {
        for (int i = 0; i < PVPCLIENT_TABLE_SIZE; i++) {
            PVPCLIENT_SIN_TABLE[i] = (float) Math.sin((i + 0.5f) / PVPCLIENT_TABLE_SIZE * Math.PI * 2.0);
        }
    }

    @Inject(method = "sin(D)F", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pvpclient$fastSinDouble(double value, CallbackInfoReturnable<Float> cir) {
        if (ModConfig.INSTANCE.fastMath) {
            cir.setReturnValue(PVPCLIENT_SIN_TABLE[(int) (value * PVPCLIENT_RAD_TO_INDEX) & PVPCLIENT_TABLE_MASK]);
        }
    }

    @Inject(method = "cos(D)F", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pvpclient$fastCosDouble(double value, CallbackInfoReturnable<Float> cir) {
        if (ModConfig.INSTANCE.fastMath) {
            cir.setReturnValue(PVPCLIENT_SIN_TABLE[(int) (value * PVPCLIENT_RAD_TO_INDEX + (PVPCLIENT_TABLE_SIZE >> 2)) & PVPCLIENT_TABLE_MASK]);
        }
    }

    @Inject(method = "sin(F)F", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pvpclient$fastSinFloat(float value, CallbackInfoReturnable<Float> cir) {
        if (ModConfig.INSTANCE.fastMath) {
            cir.setReturnValue(PVPCLIENT_SIN_TABLE[(int) (value * PVPCLIENT_RAD_TO_INDEX) & PVPCLIENT_TABLE_MASK]);
        }
    }

    @Inject(method = "cos(F)F", at = @At("HEAD"), cancellable = true, require = 0)
    private static void pvpclient$fastCosFloat(float value, CallbackInfoReturnable<Float> cir) {
        if (ModConfig.INSTANCE.fastMath) {
            cir.setReturnValue(PVPCLIENT_SIN_TABLE[(int) (value * PVPCLIENT_RAD_TO_INDEX + (PVPCLIENT_TABLE_SIZE >> 2)) & PVPCLIENT_TABLE_MASK]);
        }
    }
}
