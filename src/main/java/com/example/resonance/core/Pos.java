package com.example.resonance.core;

public record Pos(int x, int y, int z) {
    public Pos offset(int dx, int dy, int dz) {
        return new Pos(x + dx, y + dy, z + dz);
    }

    public Pos above() {
        return offset(0, 1, 0);
    }
}
