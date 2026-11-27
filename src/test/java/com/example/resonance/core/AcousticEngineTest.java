package com.example.resonance.core;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AcousticEngineTest {
    private enum Kind {
        AIR,
        WIRE,
        PYLON,
        SPEAKER
    }

    private static final class MapWorld implements AcousticWorld {
        private static final int[][] DIRECTIONS = {
                {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
        };

        private final Map<Pos, Kind> blocks = new HashMap<>();
        private final double wireAttenuation;
        private final double pylonAttenuation;

        private MapWorld() {
            this(1.0D, 0.5D);
        }

        private MapWorld(double wireAttenuation, double pylonAttenuation) {
            this.wireAttenuation = wireAttenuation;
            this.pylonAttenuation = pylonAttenuation;
        }

        private MapWorld wire(int x, int y, int z) {
            blocks.put(new Pos(x, y, z), Kind.WIRE);
            return this;
        }

        private MapWorld pylon(int x, int y, int z) {
            blocks.put(new Pos(x, y, z), Kind.PYLON);
            return this;
        }

        private MapWorld speaker(int x, int y, int z) {
            blocks.put(new Pos(x, y, z), Kind.SPEAKER);
            return this;
        }

        @Override
        public boolean isConductor(Pos pos) {
            return blocks.get(pos) == Kind.WIRE;
        }

        @Override
        public boolean isPylon(Pos pos) {
            return blocks.get(pos) == Kind.PYLON;
        }

        @Override
        public boolean isSpeaker(Pos pos) {
            return blocks.get(pos) == Kind.SPEAKER;
        }

        @Override
        public double attenuationAt(Pos pos) {
            return blocks.get(pos) == Kind.PYLON ? pylonAttenuation : wireAttenuation;
        }

        @Override
        public List<Pos> neighbors(Pos pos) {
            List<Pos> result = new ArrayList<>(DIRECTIONS.length);
            for (int[] direction : DIRECTIONS) {
                result.add(pos.offset(direction[0], direction[1], direction[2]));
            }
            return result;
        }
    }

    private static void tick(AcousticEngine engine, int times) {
        for (int i = 0; i < times; i++) {
            engine.tick();
        }
    }

    @Test
    void straightWireTriggersSpeakerAfterOneStepPerTick() {
        MapWorld world = new MapWorld();
        for (int x = 0; x <= 5; x++) {
            world.wire(x, 0, 0);
        }
        world.speaker(6, 0, 0);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.E, 8);
        tick(engine, 5);
        assertTrue(engine.drainSpeakerHits().isEmpty());

        tick(engine, 1);
        List<AcousticEngine.SpeakerHit> hits = engine.drainSpeakerHits();
        assertEquals(1, hits.size());
        assertEquals(new Pos(6, 0, 0), hits.getFirst().pos());
        assertEquals(Pitch.E, hits.getFirst().pitch());
        assertEquals(3.0D, hits.getFirst().amplitude(), 0.0001D);
        assertEquals(6, hits.getFirst().traveled());
    }

    @Test
    void wireCanTurnCorners() {
        MapWorld world = new MapWorld()
                .wire(0, 0, 0)
                .wire(1, 0, 0)
                .wire(2, 0, 0)
                .wire(2, 0, 1)
                .speaker(2, 0, 2);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.C, 10);
        tick(engine, 4);

        List<AcousticEngine.SpeakerHit> hits = engine.drainSpeakerHits();
        assertEquals(1, hits.size());
        assertEquals(new Pos(2, 0, 2), hits.getFirst().pos());
        assertEquals(7.0D, hits.getFirst().amplitude(), 0.0001D);
    }

    @Test
    void pylonTravelsUpwardOnlyAndDecaysHalfPerBlock() {
        MapWorld world = new MapWorld();
        for (int y = 0; y <= 5; y++) {
            world.pylon(0, y, 0);
        }
        world.speaker(0, 6, 0);
        world.wire(1, 0, 0);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.G, 10);
        tick(engine, 6);

        List<AcousticEngine.SpeakerHit> hits = engine.drainSpeakerHits();
        assertEquals(1, hits.size());
        assertEquals(7.5D, hits.getFirst().amplitude(), 0.0001D);
        assertEquals(6, hits.getFirst().traveled());
    }

    @Test
    void pylonNeverLeaksSideways() {
        MapWorld world = new MapWorld();
        for (int y = 0; y <= 3; y++) {
            world.pylon(0, y, 0);
        }
        world.wire(1, 1, 0);
        world.wire(2, 1, 0);
        world.speaker(3, 1, 0);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 1, 0), Pitch.G, 15);
        tick(engine, 10);

        assertTrue(engine.drainSpeakerHits().isEmpty());
    }

    @Test
    void amplitudeReachingZeroStopsPropagation() {
        MapWorld world = new MapWorld();
        for (int x = 0; x <= 10; x++) {
            world.wire(x, 0, 0);
        }
        world.speaker(11, 0, 0);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.C, 2);
        tick(engine, 60);

        assertTrue(engine.drainSpeakerHits().isEmpty());
        assertEquals(0, engine.activeCount());
    }

    @Test
    void propagationStopsAtThirtyTwoBlocks() {
        MapWorld world = new MapWorld(0.0D, 0.5D);
        for (int x = 0; x <= 40; x++) {
            world.wire(x, 0, 0);
        }
        world.speaker(33, 0, 0);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.C, 100);
        tick(engine, 40);

        assertTrue(engine.drainSpeakerHits().isEmpty());
    }

    @Test
    void speakerAtThirtySecondBlockStillTriggers() {
        MapWorld world = new MapWorld(0.0D, 0.5D);
        for (int x = 0; x <= 31; x++) {
            world.wire(x, 0, 0);
        }
        world.speaker(32, 0, 0);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.C, 100);
        tick(engine, 32);

        List<AcousticEngine.SpeakerHit> hits = engine.drainSpeakerHits();
        assertEquals(1, hits.size());
        assertEquals(32, hits.getFirst().traveled());
    }

    @Test
    void pylonStopsAtSixteenVerticalBlocks() {
        MapWorld world = new MapWorld();
        for (int y = 0; y <= 15; y++) {
            world.pylon(0, y, 0);
        }
        world.speaker(0, 16, 0);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.G, 15);
        tick(engine, 20);

        assertTrue(engine.drainSpeakerHits().isEmpty());
    }

    @Test
    void speakerOnSixteenthPylonBlockStillTriggers() {
        MapWorld world = new MapWorld();
        for (int y = 0; y <= 14; y++) {
            world.pylon(0, y, 0);
        }
        world.speaker(0, 15, 0);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.G, 15);
        tick(engine, 16);

        assertEquals(1, engine.drainSpeakerHits().size());
    }

    @Test
    void sameSpeakerTriggersOnlyOnceForOneVibration() {
        MapWorld world = new MapWorld()
                .wire(0, 0, 0)
                .wire(1, 0, 0)
                .wire(1, 0, 1)
                .wire(1, 0, -1)
                .wire(2, 0, 0)
                .speaker(3, 0, 0);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.F, 12);
        tick(engine, 4);

        assertEquals(1, engine.drainSpeakerHits().size());
    }

    @Test
    void twoTicksPerStepMatchesOneSecondForEightSegments() {
        MapWorld world = new MapWorld();
        for (int x = 0; x <= 7; x++) {
            world.wire(x, 0, 0);
        }
        world.speaker(8, 0, 0);
        AcousticEngine engine = new AcousticEngine(world, 2);

        engine.strike(new Pos(0, 0, 0), Pitch.C, 10);
        tick(engine, 15);
        assertTrue(engine.drainSpeakerHits().isEmpty());

        tick(engine, 1);
        assertEquals(1, engine.drainSpeakerHits().size());
    }

    @Test
    void waveFrontsAreSampledEveryFourBlocks() {
        MapWorld world = new MapWorld(0.0D, 0.5D);
        for (int x = 0; x <= 20; x++) {
            world.wire(x, 0, 0);
        }
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.A, 100);
        tick(engine, 20);

        List<AcousticEngine.WaveFront> fronts = engine.drainWaveFronts();
        assertEquals(5, fronts.size());
        assertEquals(4, fronts.get(0).traveled());
        assertEquals(20, fronts.get(4).traveled());
    }

    @Test
    void activeBranchesAreCappedAtFiveHundredTwelve() {
        MapWorld world = new MapWorld();
        for (int x = 0; x <= 20; x++) {
            for (int z = 0; z <= 20; z++) {
                world.wire(x, 0, z);
            }
        }
        AcousticEngine engine = new AcousticEngine(world);

        for (int i = 0; i < AcousticEngine.MAX_WAVEFRONTS + 100; i++) {
            engine.strike(new Pos(i % 20, 0, (i / 20) % 20), Pitch.C, 15);
        }

        assertTrue(engine.activeCount() <= AcousticEngine.MAX_WAVEFRONTS);
    }

    @Test
    void vibrationOlderThanSixtyTicksIsDropped() {
        MapWorld world = new MapWorld(0.0D, 0.5D);
        for (int x = 0; x <= 40; x++) {
            world.wire(x, 0, 0);
        }
        AcousticEngine engine = new AcousticEngine(world, 2);

        engine.strike(new Pos(0, 0, 0), Pitch.C, 100);
        tick(engine, AcousticEngine.MAX_AGE + 1);

        assertEquals(0, engine.activeCount());
        assertTrue(engine.drainSpeakerHits().isEmpty());
    }

    @Test
    void zeroAmplitudeStrikeIsIgnored() {
        AcousticEngine engine = new AcousticEngine(new MapWorld());
        assertEquals(0L, engine.strike(new Pos(0, 0, 0), Pitch.C, 0));
        assertEquals(0, engine.activeCount());
    }

    @Test
    void trackedSourcesArePrunedAfterAging() {
        MapWorld world = new MapWorld(0.0D, 0.5D);
        for (int x = 0; x <= 20; x++) {
            world.wire(x, 0, 0);
        }
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.C, 15);
        assertEquals(1, engine.trackedSources());

        tick(engine, AcousticEngine.MAX_AGE + 1);
        assertEquals(0, engine.trackedSources());
    }

    @Test
    void exhaustedBudgetPausesPropagation() {
        MapWorld world = new MapWorld();
        for (int x = 0; x <= 5; x++) {
            world.wire(x, 0, 0);
        }
        world.speaker(6, 0, 0);
        AcousticEngine engine = new AcousticEngine(world);

        engine.strike(new Pos(0, 0, 0), Pitch.E, 8);
        engine.tick(-1L);

        assertEquals(1, engine.activeCount());
        assertTrue(engine.drainSpeakerHits().isEmpty());

        tick(engine, 6);
        assertEquals(1, engine.drainSpeakerHits().size());
    }
}
