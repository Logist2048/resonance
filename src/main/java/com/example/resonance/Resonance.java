package com.example.resonance;

import com.example.resonance.command.ResonanceCommand;
import com.example.resonance.registry.ModBlockEntities;
import com.example.resonance.registry.ModBlocks;
import com.example.resonance.registry.ModComponents;
import com.example.resonance.registry.ModItems;
import com.example.resonance.registry.ModParticles;
import com.example.resonance.registry.ModTabs;
import com.example.resonance.util.AcousticFields;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Resonance implements ModInitializer {
    public static final String MOD_ID = "resonance";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModBlockEntities.register();
        ModComponents.register();
        ModItems.register();
        ModTabs.register();
        ModParticles.register();
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> ResonanceCommand.register(dispatcher)
        );
        ServerTickEvents.END_SERVER_TICK.register(AcousticFields::tickAll);
        LOGGER.info("[Resonance] 万物有声。声学系统初始化完成。");
    }
}
