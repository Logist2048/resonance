package com.example.resonance.core;

public record Vibration(int x, int y, int z, Pitch pitch, int amplitude, int phase, int age) {
    public Vibration withState(int newAmplitude, int newAge) {
        return new Vibration(x, y, z, pitch, newAmplitude, phase, newAge);
    }
}
