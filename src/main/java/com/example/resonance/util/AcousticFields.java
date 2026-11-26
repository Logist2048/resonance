package com.example.resonance.util;

import com.example.resonance.core.AcousticField;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.WeakHashMap;

public final class AcousticFields {
    private static final Map<Level, AcousticField> FIELDS = new WeakHashMap<>();

    private AcousticFields() {
    }

    public static AcousticField get(Level level) {
        return FIELDS.computeIfAbsent(level, ignored -> new AcousticField());
    }

    public static void tickAll(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            get(level).tick();
        }
    }
}
