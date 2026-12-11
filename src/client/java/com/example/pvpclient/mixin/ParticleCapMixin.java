package com.example.pvpclient.mixin;

import com.example.pvpclient.config.ModConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class ParticleCapMixin {
    @Inject(method = "add(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void pvpclient$filterAmbientParticles(Particle particle, CallbackInfo ci) {
        if (!ModConfig.INSTANCE.ambientParticleFilter || particle == null) return;
        String name = particle.getClass().getSimpleName();
        // Always allow combat & crit particles
        if (ModConfig.INSTANCE.forceCritParticles && (name.contains("Crit") || name.contains("Enchant") || name.contains("Damage"))) {
            return;
        }
        if (name.contains("Smoke") || name.contains("Campfire") || name.contains("Drip") || name.contains("Bubble") || name.contains("Splash") || name.contains("WaterDrop")) {
            ci.cancel();
        }
    }
}
