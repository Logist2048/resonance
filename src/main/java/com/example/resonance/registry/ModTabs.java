package com.example.resonance.registry;

import com.example.resonance.Resonance;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModTabs {
    public static final ResourceKey<CreativeModeTab> RESONANCE_KEY = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(Resonance.MOD_ID, "resonance")
    );

    public static final CreativeModeTab RESONANCE_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            RESONANCE_KEY,
            FabricCreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.CRYSTAL_SHARD))
                    .title(Component.translatable("itemGroup.resonance"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.RESONANCE_WIRE);
                        output.accept(ModItems.RESONANCE_PYLON);
                        output.accept(ModItems.RESONANCE_SPEAKER);
                        output.accept(ModItems.RESONANCE_COIL);
                        output.accept(ModItems.CRYSTAL_SHARD);
                        output.accept(ModItems.WOODEN_HAMMER);
                        output.accept(ModItems.TUNING_WRENCH);
                    })
                    .build()
    );

    private ModTabs() {
    }

    public static void register() {
        // 触发类加载完成静态注册
    }
}
