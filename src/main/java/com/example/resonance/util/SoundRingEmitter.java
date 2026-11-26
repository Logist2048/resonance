package com.example.resonance.util;

import com.example.resonance.client.particle.SoundRingParticleOptions;
import com.example.resonance.core.Pitch;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

public final class SoundRingEmitter {
    private static final int MAX_RINGS = 3;

    private SoundRingEmitter() {
    }

    public static void emit(ServerLevel level, BlockPos pos, Pitch pitch, int amplitude) {
        int rings = Math.max(1, Math.min(MAX_RINGS, 1 + amplitude / 3));
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.5D;
        double z = pos.getZ() + 0.5D;
        for (int ring = 0; ring < rings; ring++) {
            level.sendParticles(
                    new SoundRingParticleOptions(pitch.ordinal(), amplitude, ring),
                    x,
                    y,
                    z,
                    1,
                    0.0D,
                    0.0D,
                    0.0D,
                    0.0D
            );
        }
    }
}
