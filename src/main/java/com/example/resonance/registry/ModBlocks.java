package com.example.resonance.registry;

import com.example.resonance.Resonance;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ModBlocks {
    public static final Block RESONANCE_WIRE = register(
            "resonance_wire",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.6f)
                    .sound(SoundType.COPPER)
                    .noOcclusion()
            )
    );

    private ModBlocks() {
    }

    private static Block register(String name, Block block) {
        return Registry.register(
                BuiltInRegistries.BLOCK,
                Identifier.fromNamespaceAndPath(Resonance.MOD_ID, name),
                block
        );
    }

    public static void register() {
        // 触发类加载完成静态注册
    }
}
