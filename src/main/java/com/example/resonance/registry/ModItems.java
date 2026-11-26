package com.example.resonance.registry;

import com.example.resonance.Resonance;
import com.example.resonance.item.ResonanceHammerItem;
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
    public static final Item CRYSTAL_SHARD = register(
            "crystal_shard",
            key -> new Item(new Item.Properties().setId(key))
    );
    public static final Item WOODEN_HAMMER = register(
            "wooden_hammer",
            key -> new ResonanceHammerItem(6, 120, key)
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
