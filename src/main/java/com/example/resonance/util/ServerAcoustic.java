package com.example.resonance.util;

import com.example.resonance.Resonance;
import com.example.resonance.block.SpeakerBlock;
import com.example.resonance.blockentity.AcousticDeviceBlockEntity;
import com.example.resonance.core.AcousticEngine;
import com.example.resonance.core.Pitch;
import com.example.resonance.core.Pos;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

public final class ServerAcoustic {
    public static final int TICKS_PER_STEP = 2;
    public static final long TICK_BUDGET_NANOS = 2_000_000L;
    private static final double MIN_VOLUME = 0.3D;
    private static final double MAX_VOLUME = 1.0D;
    private static final int AMPLITUDE_SCALE = 15;

    private static final Map<ServerLevel, ServerAcoustic> INSTANCES = new WeakHashMap<>();

    private final ServerLevel level;
    private final AcousticEngine engine;

    private long lastTickNanos;
    private long maxTickNanos;
    private long totalTickNanos;
    private long tickSamples;
    private long speakerHitsTotal;

    private ServerAcoustic(ServerLevel level) {
        this.level = level;
        this.engine = new AcousticEngine(new ServerAcousticWorld(level), TICKS_PER_STEP);
    }

    public static ServerAcoustic get(ServerLevel level) {
        return INSTANCES.computeIfAbsent(level, ServerAcoustic::new);
    }

    public static void tickAll(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            get(level).tick();
        }
    }

    public static void strike(Level level, BlockPos pos, Pitch pitch, int amplitude) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        ServerAcoustic acoustic = get(serverLevel);
        Pos source = new Pos(pos.getX(), pos.getY(), pos.getZ());
        acoustic.engine.strike(source, pitch, amplitude);
        acoustic.recordSource(serverLevel, pos, pitch, amplitude);
    }

    private void tick() {
        boolean busy = engine.activeCount() > 0;
        long start = System.nanoTime();
        engine.tick(TICK_BUDGET_NANOS);

        List<AcousticEngine.SpeakerHit> hits = engine.drainSpeakerHits();
        for (AcousticEngine.SpeakerHit hit : hits) {
            handleSpeakerHit(hit);
        }
        logSpeakerHits(hits);

        Set<Pos> emitted = new HashSet<>();
        for (AcousticEngine.WaveFront front : engine.drainWaveFronts()) {
            if (emitted.add(front.pos())) {
                SoundRingEmitter.emit(level, ServerAcousticWorld.toBlockPos(front.pos()),
                        front.pitch(), toAmplitude(front.amplitude()));
            }
        }

        lastTickNanos = System.nanoTime() - start;
        if (busy) {
            maxTickNanos = Math.max(maxTickNanos, lastTickNanos);
            totalTickNanos += lastTickNanos;
            tickSamples++;
        }
    }

    private void handleSpeakerHit(AcousticEngine.SpeakerHit hit) {
        BlockPos pos = ServerAcousticWorld.toBlockPos(hit.pos());
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof SpeakerBlock)) {
            return;
        }

        int amplitude = toAmplitude(hit.amplitude());
        double volume = Math.max(MIN_VOLUME, Math.min(MAX_VOLUME, hit.amplitude() / AMPLITUDE_SCALE));
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.BLOCKS,
                (float) volume, hit.pitch().pitchFactor());
        SoundRingEmitter.emit(level, pos, hit.pitch(), amplitude);
        recordDevice(pos, hit.pitch(), hit.amplitude());
        speakerHitsTotal++;
    }

    private void logSpeakerHits(List<AcousticEngine.SpeakerHit> hits) {
        if (hits.isEmpty()) {
            return;
        }
        if (hits.size() == 1) {
            AcousticEngine.SpeakerHit hit = hits.getFirst();
            BlockPos pos = ServerAcousticWorld.toBlockPos(hit.pos());
            Resonance.LOGGER.info("[Resonance] 扬声器触发 pos=({},{},{}) pitch={} amp={} delay={}t ({}ms)",
                    pos.getX(), pos.getY(), pos.getZ(), hit.pitch().noteName(),
                    String.format("%.2f", hit.amplitude()), hit.delayTicks(),
                    String.format("%.1f", hit.delayTicks() * 50.0D));
            return;
        }
        AcousticEngine.SpeakerHit first = hits.getFirst();
        BlockPos firstPos = ServerAcousticWorld.toBlockPos(first.pos());
        Resonance.LOGGER.info("[Resonance] 扬声器触发 {} 个（同 tick），首个 pos=({},{},{}) pitch={} amp={} delay={}t ({}ms)",
                hits.size(), firstPos.getX(), firstPos.getY(), firstPos.getZ(),
                first.pitch().noteName(), String.format("%.2f", first.amplitude()),
                first.delayTicks(), String.format("%.1f", first.delayTicks() * 50.0D));
    }

    private void recordSource(ServerLevel level, BlockPos pos, Pitch pitch, int amplitude) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof com.example.resonance.block.PylonBlock
                || state.getBlock() instanceof SpeakerBlock) {
            recordDevice(pos, pitch, amplitude);
        }
    }

    private void recordDevice(BlockPos pos, Pitch pitch, double amplitude) {
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof AcousticDeviceBlockEntity device) {
            device.record(pitch, amplitude);
        }
    }

    private static int toAmplitude(double amplitude) {
        return Math.max(1, Math.min(AMPLITUDE_SCALE, (int) Math.round(amplitude)));
    }

    public void resetStats() {
        lastTickNanos = 0L;
        maxTickNanos = 0L;
        totalTickNanos = 0L;
        tickSamples = 0L;
        speakerHitsTotal = 0L;
    }

    public String stats() {
        double averageMs = tickSamples == 0 ? 0.0D : totalTickNanos / 1_000_000.0D / tickSamples;
        double maxMs = maxTickNanos / 1_000_000.0D;
        double lastMs = lastTickNanos / 1_000_000.0D;
        return String.format("active=%d samples=%d hits=%d last=%.3fms avg=%.3fms max=%.3fms",
                engine.activeCount(), tickSamples, speakerHitsTotal, lastMs, averageMs, maxMs);
    }
}
