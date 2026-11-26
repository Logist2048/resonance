package com.example.resonance.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PitchTest {
    @Test
    void hasSevenNotesInOrder() {
        assertEquals(7, Pitch.values().length);
        assertEquals(Pitch.C, Pitch.values()[0]);
        assertEquals(Pitch.B, Pitch.values()[6]);
    }

    @Test
    void pitchFactorGrowsWithNote() {
        float previous = 0.0F;
        for (Pitch pitch : Pitch.values()) {
            float factor = pitch.pitchFactor();
            assertTrue(factor > previous, pitch + " should be higher than the previous pitch");
            previous = factor;
        }
        assertEquals(1.0F, Pitch.C.pitchFactor(), 0.0001F);
    }

    @Test
    void resolvesOutOfRangeToStone() {
        assertEquals(Pitch.E, Pitch.of(-1));
        assertEquals(Pitch.E, Pitch.of(7));
        assertEquals(Pitch.G, Pitch.of(4));
    }
}
