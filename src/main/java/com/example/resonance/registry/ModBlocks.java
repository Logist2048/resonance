package com.example.resonance.registry;

import com.example.resonance.Resonance;
import com.example.resonance.block.PylonBlock;
import com.example.resonance.block.SpeakerBlock;
import com.example.resonance.block.WireBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;

public final class ModBlocks {
    public static final Block RESONANCE_WIRE = register(
            "resonance_wire",
            key -> new WireBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.6f)
                    .sound(SoundType.COPPER)
                    .noOcclusion()
                    .setId(key)
            )
    );

    public static final Block RESONANCE_PYLON = register(
            "resonance_pylon",
            key -> new PylonBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(1.2f)
                    .sound(SoundType.METAL)
                    .setId(key)
            )
    );

    public static final Block RESONANCE_SPEAKER = register(
            "resonance_speaker",
            key -> new SpeakerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(1.0f)
                    .sound(SoundType.WOOD)
                    .setId(key)
            )
    );

    private ModBlocks() {
    }

    private static Block register(String name, Function<ResourceKey<Block>, Block> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(Resonance.MOD_ID, name);
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
        return Registry.register(BuiltInRegistries.BLOCK, id, factory.apply(key));
    }

    public static void register() {
    }
}
