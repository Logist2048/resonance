package com.example.resonance.registry;

import com.example.resonance.Resonance;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class ModItems {
    public static final BlockItem RESONANCE_WIRE = register(
            "resonance_wire",
            new BlockItem(ModBlocks.RESONANCE_WIRE, new Item.Properties())
    );
    public static final Item CRYSTAL_SHARD = register(
            "crystal_shard",
            new Item(new Item.Properties())
    );

    private ModItems() {
    }

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(
                BuiltInRegistries.ITEM,
                Identifier.fromNamespaceAndPath(Resonance.MOD_ID, name),
                item
        );
    }

    public static void register() {
        // 触发类加载完成静态注册
    }
}
