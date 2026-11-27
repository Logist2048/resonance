package com.example.resonance.registry;

import com.example.resonance.Resonance;
import com.example.resonance.component.DeviceState;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class ModComponents {
    public static final DataComponentType<DeviceState> DEVICE_STATE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            Identifier.fromNamespaceAndPath(Resonance.MOD_ID, "device_state"),
            DataComponentType.<DeviceState>builder()
                    .persistent(DeviceState.CODEC)
                    .build()
    );

    private ModComponents() {
    }

    public static void register() {
    }
}
