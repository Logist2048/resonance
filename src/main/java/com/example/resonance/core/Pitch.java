package com.example.resonance.core;

public enum Pitch {
    C("C", "wood", 12, 0xE0B44A),
    D("D", "earth", 14, 0x9C7B4E),
    E("E", "stone", 16, 0x9A9A9A),
    F("F", "metal", 17, 0xB9C4D0),
    G("G", "crystal", 19, 0x63C7C0),
    A("A", "organic", 21, 0x7AA05C),
    B("B", "void", 23, 0x4B3E5C);

    public static final int COUNT = 7;

    private final String noteName;
    private final String materialKey;
    private final int note;
    private final int color;

    Pitch(String noteName, String materialKey, int note, int color) {
        this.noteName = noteName;
        this.materialKey = materialKey;
        this.note = note;
        this.color = color;
    }

    public String noteName() {
        return noteName;
    }

    public String materialKey() {
        return materialKey;
    }

    public int note() {
        return note;
    }

    public int color() {
        return color;
    }

    public float red() {
        return ((color >> 16) & 0xFF) / 255.0F;
    }

    public float green() {
        return ((color >> 8) & 0xFF) / 255.0F;
    }

    public float blue() {
        return (color & 0xFF) / 255.0F;
    }

    public float pitchFactor() {
        return (float) Math.pow(2.0D, (note - 12) / 12.0D);
    }

    public String translationKey() {
        return "pitch.resonance." + materialKey;
    }

    public static Pitch of(int index) {
        if (index < 0 || index >= COUNT) {
            return E;
        }
        return values()[index];
    }
}
