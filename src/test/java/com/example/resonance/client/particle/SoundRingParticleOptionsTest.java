package com.example.resonance.client.particle;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SoundRingParticleOptionsTest {
    @Test
    void streamCodecRoundTrips() {
        SoundRingParticleOptions original = new SoundRingParticleOptions(4, 13, 2);
        ByteBuf buffer = Unpooled.buffer();
        try {
            SoundRingParticleOptions.STREAM_CODEC.encode(buffer, original);
            SoundRingParticleOptions decoded = SoundRingParticleOptions.STREAM_CODEC.decode(buffer);
            assertEquals(original, decoded);
        } finally {
            buffer.release();
        }
    }

    @Test
    void streamCodecRoundTripsZeroValues() {
        SoundRingParticleOptions original = new SoundRingParticleOptions(0, 0, 0);
        ByteBuf buffer = Unpooled.buffer();
        try {
            SoundRingParticleOptions.STREAM_CODEC.encode(buffer, original);
            assertEquals(original, SoundRingParticleOptions.STREAM_CODEC.decode(buffer));
        } finally {
            buffer.release();
        }
    }
}