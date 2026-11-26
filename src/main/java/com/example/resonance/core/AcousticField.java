package com.example.resonance.core;

import java.util.ArrayList;
import java.util.List;

public final class AcousticField {
    public static final int MAX_VIBRATIONS = 512;
    public static final int MAX_AGE = 60;
    public static final int DECAY_INTERVAL = 4;
    public static final int MAX_AMPLITUDE = 15;

    private final List<Vibration> vibrations = new ArrayList<>();

    public boolean strike(int x, int y, int z, Pitch pitch, int amplitude) {
        if (pitch == null || amplitude <= 0) {
            return false;
        }
        if (vibrations.size() >= MAX_VIBRATIONS) {
            evictWeakest();
        }
        int clamped = Math.min(MAX_AMPLITUDE, amplitude);
        int phase = Math.floorMod(x * 31 + y * 17 + z * 13, 8);
        vibrations.add(new Vibration(x, y, z, pitch, clamped, phase, 0));
        return true;
    }

    public void tick() {
        if (vibrations.isEmpty()) {
            return;
        }
        List<Vibration> next = new ArrayList<>(vibrations.size());
        for (Vibration vibration : vibrations) {
            int age = vibration.age() + 1;
            int amplitude = vibration.amplitude();
            if (age % DECAY_INTERVAL == 0) {
                amplitude--;
            }
            if (age > MAX_AGE || amplitude <= 0) {
                continue;
            }
            next.add(vibration.withState(amplitude, age));
        }
        vibrations.clear();
        vibrations.addAll(next);
    }

    public List<Vibration> active() {
        return List.copyOf(vibrations);
    }

    public int size() {
        return vibrations.size();
    }

    public void clear() {
        vibrations.clear();
    }

    private void evictWeakest() {
        int weakestIndex = 0;
        Vibration weakest = vibrations.get(0);
        for (int i = 1; i < vibrations.size(); i++) {
            Vibration candidate = vibrations.get(i);
            if (candidate.amplitude() < weakest.amplitude()
                    || (candidate.amplitude() == weakest.amplitude() && candidate.age() > weakest.age())) {
                weakest = candidate;
                weakestIndex = i;
            }
        }
        vibrations.remove(weakestIndex);
    }
}
