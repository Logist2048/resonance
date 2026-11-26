package com.example.resonance.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AcousticFieldTest {
    @Test
    void strikeAddsVibration() {
        AcousticField field = new AcousticField();
        assertTrue(field.strike(1, 2, 3, Pitch.E, 6));
        assertEquals(1, field.size());
        Vibration vibration = field.active().getFirst();
        assertEquals(1, vibration.x());
        assertEquals(2, vibration.y());
        assertEquals(3, vibration.z());
        assertEquals(Pitch.E, vibration.pitch());
        assertEquals(6, vibration.amplitude());
        assertEquals(0, vibration.age());
    }

    @Test
    void amplitudeDecaysEveryFourTicks() {
        AcousticField field = new AcousticField();
        field.strike(0, 0, 0, Pitch.C, 6);
        for (int i = 0; i < 4; i++) {
            field.tick();
        }
        assertEquals(5, field.active().getFirst().amplitude());
        assertEquals(4, field.active().getFirst().age());
    }

    @Test
    void vibrationExpiresAfterSixtyTicks() {
        AcousticField field = new AcousticField();
        field.strike(0, 0, 0, Pitch.C, 15);
        for (int i = 0; i < AcousticField.MAX_AGE; i++) {
            field.tick();
        }
        assertEquals(0, field.size());
    }

    @Test
    void negativeAmplitudeIsIgnored() {
        AcousticField field = new AcousticField();
        assertFalse(field.strike(0, 0, 0, Pitch.C, 0));
        assertEquals(0, field.size());
    }

    @Test
    void fieldIsCappedAtMaxVibrations() {
        AcousticField field = new AcousticField();
        for (int i = 0; i < AcousticField.MAX_VIBRATIONS + 10; i++) {
            field.strike(i, 0, 0, Pitch.C, 1 + i % 15);
        }
        assertEquals(AcousticField.MAX_VIBRATIONS, field.size());
    }
}
