package com.example.resonance.registry;

import com.example.resonance.Resonance;
import com.example.resonance.client.particle.SoundRingParticleOptions;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class ModParticles {
    public static final ParticleType<SoundRingParticleOptions> SOUND_RING = register(
            "sound_ring",
            FabricParticleTypes.complex(
                    SoundRingParticleOptions.CODEC,
                    SoundRingParticleOptions.STREAM_CODEC
            )
    );

    private ModParticles() {
    }

    private static <T extends net.minecraft.core.particles.ParticleOptions> ParticleType<T> register(
            String name, ParticleType<T> type) {
        return Registry.register(
                BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(Resonance.MOD_ID, name),
                type
        );
    }

    public static void register() {
    }
}
