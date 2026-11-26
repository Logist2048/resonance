package com.example.resonance.client.particle;

import com.example.resonance.registry.ModParticles;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record SoundRingParticleOptions(int pitch, int amplitude, int ring) implements ParticleOptions {
    public static final MapCodec<SoundRingParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    com.mojang.serialization.Codec.INT.fieldOf("pitch").forGetter(SoundRingParticleOptions::pitch),
                    com.mojang.serialization.Codec.INT.fieldOf("amplitude").forGetter(SoundRingParticleOptions::amplitude),
                    com.mojang.serialization.Codec.INT.fieldOf("ring").forGetter(SoundRingParticleOptions::ring)
            ).apply(instance, SoundRingParticleOptions::new)
    );

    public static final StreamCodec<ByteBuf, SoundRingParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT,
                    SoundRingParticleOptions::pitch,
                    ByteBufCodecs.VAR_INT,
                    SoundRingParticleOptions::amplitude,
                    ByteBufCodecs.VAR_INT,
                    SoundRingParticleOptions::ring,
                    SoundRingParticleOptions::new
            );

    @Override
    public ParticleType<SoundRingParticleOptions> getType() {
        return ModParticles.SOUND_RING;
    }
}
