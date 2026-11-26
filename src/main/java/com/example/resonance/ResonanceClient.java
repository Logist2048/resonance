package com.example.resonance;

import com.example.resonance.client.particle.SoundRingParticle;
import com.example.resonance.registry.ModParticles;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;

public class ResonanceClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ParticleProviderRegistry.getInstance().register(
                ModParticles.SOUND_RING,
                SoundRingParticle.Provider::new
        );
    }
}
