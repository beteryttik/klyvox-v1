package com.klyvox.mixin;

import com.klyvox.particles.ParticleLimiter;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {

    /**
     * Гейт на добавление частиц. NOTE: точное имя метода в 26.2 сверяется
     * при первой сборке (addParticle(...)); если сигнатура иная — поменять
     * target/тип инъекции на соответствующий вход в ParticleManager.
     */
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V",
            at = @At("HEAD"), cancellable = true)
    private void klyvox$gate(CallbackInfo ci) {
        if (!ParticleLimiter.allowSpawn()) {
            ci.cancel();
        }
    }
}
