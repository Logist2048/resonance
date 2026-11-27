package com.example.resonance.registry;

import com.example.resonance.Resonance;
import com.example.resonance.item.DeviceBlockItem;
import com.example.resonance.item.ResonanceHammerItem;
import com.example.resonance.item.TuningWrenchItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public final class ModItems {
    public static final BlockItem RESONANCE_WIRE = register(
            "resonance_wire",
            key -> new BlockItem(ModBlocks.RESONANCE_WIRE, new Item.Properties().setId(key))
    );
    public static final BlockItem RESONANCE_PYLON = register(
            "resonance_pylon",
            key -> new DeviceBlockItem(ModBlocks.RESONANCE_PYLON, new Item.Properties().setId(key))
    );
    public static final BlockItem RESONANCE_SPEAKER = register(
            "resonance_speaker",
            key -> new DeviceBlockItem(ModBlocks.RESONANCE_SPEAKER, new Item.Properties().setId(key))
    );
    public static final Item RESONANCE_COIL = register(
            "resonance_coil",
            key -> new Item(new Item.Properties().setId(key))
    );
    public static final Item CRYSTAL_SHARD = register(
            "crystal_shard",
            key -> new Item(new Item.Properties().setId(key))
    );
    public static final Item WOODEN_HAMMER = register(
            "wooden_hammer",
            key -> new ResonanceHammerItem(15, 120, key)
    );
    public static final Item TUNING_WRENCH = register(
            "tuning_wrench",
            key -> new TuningWrenchItem(180, key)
    );

    private ModItems() {
    }

    private static <T extends Item> T register(String name, Function<ResourceKey<Item>, T> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(Resonance.MOD_ID, name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        return Registry.register(BuiltInRegistries.ITEM, id, factory.apply(key));
    }

    public static void register() {
    }
}
