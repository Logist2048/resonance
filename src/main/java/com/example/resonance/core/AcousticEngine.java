package com.example.resonance.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class AcousticEngine {
    public static final int MAX_WAVEFRONTS = 512;
    public static final int MAX_AGE = 60;
    public static final int MAX_RANGE = 32;
    public static final int PYLON_RANGE = 16;
    public static final int SAMPLE_INTERVAL = 4;
    public static final int DEFAULT_TICKS_PER_STEP = 1;

    private static final int[][] DIRECTIONS = {
            {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };

    public record SpeakerHit(long sourceId, Pos pos, Pitch pitch, double amplitude, int traveled,
                             int delayTicks) {
    }

    public record WaveFront(long sourceId, Pos pos, Pitch pitch, double amplitude, int traveled) {
    }

    private static final class Branch {
        private final long sourceId;
        private final Pitch pitch;
        private final int sourceTick;
        private Pos pos;
        private double amplitude;
        private int traveled;
        private int age;
        private int step;
        private boolean inPylon;
        private int pylonStartY;
        private final Set<Pos> visited;

        private Branch(long sourceId, Pitch pitch, int sourceTick, Pos pos, double amplitude,
                       int traveled, int age, boolean inPylon, int pylonStartY, Set<Pos> visited) {
            this.sourceId = sourceId;
            this.pitch = pitch;
            this.sourceTick = sourceTick;
            this.pos = pos;
            this.amplitude = amplitude;
            this.traveled = traveled;
            this.age = age;
            this.inPylon = inPylon;
            this.pylonStartY = pylonStartY;
            this.visited = visited;
        }
    }

    private final AcousticWorld world;
    private final int ticksPerStep;
    private final List<Branch> branches = new ArrayList<>();
    private final List<SpeakerHit> speakerHits = new ArrayList<>();
    private final List<WaveFront> waveFronts = new ArrayList<>();
    private final Map<Long, Set<Pos>> triggered = new HashMap<>();
    private final Map<Long, Long> sourceStartTicks = new HashMap<>();
    private long nextSourceId = 1L;
    private long tickCount;

    public AcousticEngine(AcousticWorld world) {
        this(world, DEFAULT_TICKS_PER_STEP);
    }

    public AcousticEngine(AcousticWorld world, int ticksPerStep) {
        if (world == null) {
            throw new IllegalArgumentException("world must not be null");
        }
        if (ticksPerStep < 1) {
            throw new IllegalArgumentException("ticksPerStep must be at least 1");
        }
        this.world = world;
        this.ticksPerStep = ticksPerStep;
    }

    public long strike(Pos pos, Pitch pitch, int amplitude) {
        if (pos == null || pitch == null || amplitude <= 0) {
            return 0L;
        }
        if (branches.size() >= MAX_WAVEFRONTS) {
            evictWeakest();
        }
        Set<Pos> visited = new HashSet<>();
        visited.add(pos);
        boolean inPylon = world.isPylon(pos);
        long sourceId = nextSourceId++;
        sourceStartTicks.put(sourceId, tickCount);
        branches.add(new Branch(sourceId, pitch, (int) tickCount, pos, amplitude, 0, 0,
                inPylon, inPylon ? pos.y() : 0, visited));
        return sourceId;
    }

    public void tick() {
        tick(Long.MAX_VALUE);
    }

    public void tick(long budgetNanos) {
        if (branches.isEmpty()) {
            if (!sourceStartTicks.isEmpty()) {
                tickCount++;
                pruneSources();
            }
            return;
        }
        tickCount++;
        long startedAt = System.nanoTime();
        List<Branch> next = new ArrayList<>(branches.size());
        for (Branch branch : branches) {
            if (System.nanoTime() - startedAt > budgetNanos) {
                next.add(branch);
                continue;
            }
            branch.age++;
            if (branch.age > MAX_AGE) {
                continue;
            }
            branch.step++;
            if (branch.step < ticksPerStep) {
                next.add(branch);
                continue;
            }
            branch.step = 0;
            expand(branch, next);
        }
        branches.clear();
        branches.addAll(next);
        trimToLimit();
        pruneSources();
    }

    public List<SpeakerHit> drainSpeakerHits() {
        if (speakerHits.isEmpty()) {
            return List.of();
        }
        List<SpeakerHit> drained = List.copyOf(speakerHits);
        speakerHits.clear();
        return drained;
    }

    public List<WaveFront> drainWaveFronts() {
        if (waveFronts.isEmpty()) {
            return List.of();
        }
        List<WaveFront> drained = List.copyOf(waveFronts);
        waveFronts.clear();
        return drained;
    }

    public int activeCount() {
        return branches.size();
    }

    public int trackedSources() {
        return sourceStartTicks.size();
    }

    public int ticksPerStep() {
        return ticksPerStep;
    }

    public void clear() {
        branches.clear();
        speakerHits.clear();
        waveFronts.clear();
        triggered.clear();
        sourceStartTicks.clear();
    }

    private void expand(Branch branch, List<Branch> next) {
        for (Pos neighbor : world.neighbors(branch.pos)) {
            if (branch.visited.contains(neighbor)) {
                continue;
            }
            int traveled = branch.traveled + 1;
            if (traveled > MAX_RANGE) {
                continue;
            }
            if (branch.inPylon) {
                if (neighbor.x() != branch.pos.x() || neighbor.z() != branch.pos.z()
                        || neighbor.y() != branch.pos.y() + 1) {
                    continue;
                }
                if (neighbor.y() - branch.pylonStartY + 1 > PYLON_RANGE) {
                    continue;
                }
            }

            if (world.isSpeaker(neighbor)) {
                triggerSpeaker(branch, neighbor, branch.amplitude, traveled);
                continue;
            }

            double attenuation = world.attenuationAt(neighbor);
            double amplitude = branch.amplitude - attenuation;
            if (amplitude <= 0.0D) {
                continue;
            }

            boolean neighborIsPylon = world.isPylon(neighbor);
            boolean neighborIsConductor = world.isConductor(neighbor);
            if (!neighborIsPylon && !neighborIsConductor) {
                continue;
            }

            boolean entersPylon = neighborIsPylon && !branch.inPylon;
            boolean nextInPylon = neighborIsPylon;
            int nextPylonStartY = entersPylon ? neighbor.y() : branch.pylonStartY;

            Set<Pos> visited = new HashSet<>(branch.visited);
            visited.add(neighbor);
            Branch advanced = new Branch(branch.sourceId, branch.pitch, branch.sourceTick,
                    neighbor, amplitude, traveled, branch.age, nextInPylon, nextPylonStartY, visited);
            next.add(advanced);

            if (traveled % SAMPLE_INTERVAL == 0) {
                waveFronts.add(new WaveFront(branch.sourceId, neighbor, branch.pitch, amplitude, traveled));
            }
        }
    }

    private void triggerSpeaker(Branch branch, Pos speaker, double amplitude, int traveled) {
        Set<Pos> speakers = triggered.computeIfAbsent(branch.sourceId, ignored -> new HashSet<>());
        if (!speakers.add(speaker)) {
            return;
        }
        speakerHits.add(new SpeakerHit(branch.sourceId, speaker, branch.pitch, amplitude,
                traveled, (int) tickCount - branch.sourceTick));
    }

    private void pruneSources() {
        Iterator<Map.Entry<Long, Long>> iterator = sourceStartTicks.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Long, Long> entry = iterator.next();
            if (tickCount - entry.getValue() > MAX_AGE) {
                triggered.remove(entry.getKey());
                iterator.remove();
            }
        }
    }

    private void trimToLimit() {
        if (branches.size() <= MAX_WAVEFRONTS) {
            return;
        }
        branches.sort((left, right) -> Double.compare(right.amplitude, left.amplitude));
        List<Branch> kept = new ArrayList<>(branches.subList(0, MAX_WAVEFRONTS));
        branches.clear();
        branches.addAll(kept);
    }

    private void evictWeakest() {
        int weakestIndex = 0;
        Branch weakest = branches.getFirst();
        for (int i = 1; i < branches.size(); i++) {
            Branch candidate = branches.get(i);
            if (candidate.amplitude < weakest.amplitude
                    || (candidate.amplitude == weakest.amplitude && candidate.age > weakest.age)) {
                weakest = candidate;
                weakestIndex = i;
            }
        }
        branches.remove(weakestIndex);
    }

}
