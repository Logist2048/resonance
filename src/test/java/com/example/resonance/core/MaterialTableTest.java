package com.example.resonance.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MaterialTableTest {
    @Test
    void mapsEveryMaterialToItsPitch() {
        assertEquals(Pitch.C, MaterialTable.fromMaterial(MaterialTable.Material.WOOD));
        assertEquals(Pitch.D, MaterialTable.fromMaterial(MaterialTable.Material.EARTH));
        assertEquals(Pitch.E, MaterialTable.fromMaterial(MaterialTable.Material.STONE));
        assertEquals(Pitch.F, MaterialTable.fromMaterial(MaterialTable.Material.METAL));
        assertEquals(Pitch.G, MaterialTable.fromMaterial(MaterialTable.Material.CRYSTAL));
        assertEquals(Pitch.A, MaterialTable.fromMaterial(MaterialTable.Material.ORGANIC));
        assertEquals(Pitch.B, MaterialTable.fromMaterial(MaterialTable.Material.VOID));
    }

    @Test
    void fallsBackToStone() {
        assertEquals(Pitch.E, MaterialTable.fromMaterial(null));
    }
}
