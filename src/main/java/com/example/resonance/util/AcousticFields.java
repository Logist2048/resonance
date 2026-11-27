package com.example.resonance.util;

import com.example.resonance.core.Pitch;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

public final class AcousticFields {
    private AcousticFields() {
    }

    public static void tickAll(MinecraftServer server) {
        ServerAcoustic.tickAll(server);
    }

    public static void strike(Level level, BlockPos pos, Pitch pitch, int amplitude) {
        ServerAcoustic.strike(level, pos, pitch, amplitude);
    }

    public static String stats(ServerLevel level) {
        return ServerAcoustic.get(level).stats();
    }

    public static void resetStats(ServerLevel level) {
        ServerAcoustic.get(level).resetStats();
    }
}
