package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true, require = 0)
    private void pvpclient$minimalParticles(ParticleOptions options, double x, double y, double z, double xd, double yd, double zd, CallbackInfoReturnable<Particle> cir) {
        if (ModConfig.INSTANCE.minimalParticles) {
            if (options.getType() == ParticleTypes.EXPLOSION
                    || options.getType() == ParticleTypes.EXPLOSION_EMITTER
                    || options.getType() == ParticleTypes.CAMPFIRE_COSY_SMOKE
                    || options.getType() == ParticleTypes.LARGE_SMOKE
                    || options.getType() == ParticleTypes.SMOKE) {
                cir.setReturnValue(null);
            }
        }
    }
}
