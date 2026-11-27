package com.example.resonance.registry;

import com.example.resonance.Resonance;
import com.example.resonance.blockentity.AcousticDeviceBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

public final class ModBlockEntities {
    public static final BlockEntityType<AcousticDeviceBlockEntity> ACOUSTIC_DEVICE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(Resonance.MOD_ID, "acoustic_device"),
            new BlockEntityType<>(
                    AcousticDeviceBlockEntity::new,
                    Set.of(ModBlocks.RESONANCE_PYLON, ModBlocks.RESONANCE_SPEAKER)
            )
    );

    private ModBlockEntities() {
    }

    public static void register() {
    }
}
