package com.example.resonance.core;

public final class MaterialTable {
    public enum Material {
        WOOD,
        EARTH,
        STONE,
        METAL,
        CRYSTAL,
        ORGANIC,
        VOID
    }

    private MaterialTable() {
    }

    public static Pitch fromMaterial(Material material) {
        if (material == null) {
            return Pitch.E;
        }
        return switch (material) {
            case WOOD -> Pitch.C;
            case EARTH -> Pitch.D;
            case STONE -> Pitch.E;
            case METAL -> Pitch.F;
            case CRYSTAL -> Pitch.G;
            case ORGANIC -> Pitch.A;
            case VOID -> Pitch.B;
        };
    }
}
