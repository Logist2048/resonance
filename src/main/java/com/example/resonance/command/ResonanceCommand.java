package com.example.resonance.command;

import com.example.resonance.Resonance;
import com.example.resonance.core.Pitch;
import com.example.resonance.util.AcousticFields;
import com.example.resonance.util.ServerAcoustic;
import com.example.resonance.util.SoundRingEmitter;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.Locale;

public final class ResonanceCommand {
    private static final int DEFAULT_AMPLITUDE = 6;

    private ResonanceCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("resonance")
                .then(Commands.literal("strike")
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .executes(context -> strike(context, Pitch.E, DEFAULT_AMPLITUDE))
                                .then(Commands.argument("pitch", StringArgumentType.word())
                                        .executes(context -> strike(context,
                                                parsePitch(StringArgumentType.getString(context, "pitch")),
                                                DEFAULT_AMPLITUDE))
                                        .then(Commands.argument("amp", IntegerArgumentType.integer(1, 15))
                                                .executes(context -> strike(context,
                                                        parsePitch(StringArgumentType.getString(context, "pitch")),
                                                        IntegerArgumentType.getInteger(context, "amp")))))))
                .then(Commands.literal("stats")
                        .executes(ResonanceCommand::stats)
                        .then(Commands.literal("reset")
                                .executes(ResonanceCommand::resetStats)))
                .then(Commands.literal("transformers")
                        .executes(ResonanceCommand::transformers))
        );
    }

    private static int strike(CommandContext<CommandSourceStack> context, Pitch pitch, int amplitude) {
        ServerLevel level = context.getSource().getLevel();
        BlockPos pos = BlockPosArgument.getBlockPos(context, "pos");
        AcousticFields.strike(level, pos, pitch, amplitude);
        SoundRingEmitter.emit(level, pos, pitch, amplitude);
        level.playSound(null, pos, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.BLOCKS,
                1.0F, pitch.pitchFactor());
        context.getSource().sendSuccess(
                () -> Component.literal("[Resonance] 已注入 " + pitch.noteName() + " 振幅 " + amplitude
                        + " @ " + pos.toShortString() + "（每格 " + ServerAcoustic.TICKS_PER_STEP + " tick）"),
                false
        );
        return 1;
    }

    private static int stats(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        String stats = AcousticFields.stats(level);
        context.getSource().sendSuccess(() -> Component.literal("[Resonance] 声学引擎 " + stats), false);
        return 1;
    }

    private static int resetStats(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        AcousticFields.resetStats(level);
        context.getSource().sendSuccess(() -> Component.literal("[Resonance] 声学引擎统计已重置"), false);
        return 1;
    }

    private static int transformers(CommandContext<CommandSourceStack> context) {
        ServerLevel level = context.getSource().getLevel();
        var registry = level.registryAccess().lookupOrThrow(Registries.BLOCK_TRANSFORMER);
        StringBuilder summary = new StringBuilder();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            Direction next = facing.getClockWise();
            String name = "tuning_wrench_" + facing.getName() + "_to_" + next.getName();
            boolean present = registry.getOptional(ResourceKey.create(
                    Registries.BLOCK_TRANSFORMER,
                    Identifier.fromNamespaceAndPath(Resonance.MOD_ID, name)
            )).isPresent();
            summary.append(name).append('=').append(present).append(' ');
        }
        String message = summary.toString().trim();
        context.getSource().sendSuccess(() -> Component.literal("[Resonance] " + message), false);
        return 1;
    }

    private static Pitch parsePitch(String value) {
        try {
            return Pitch.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return Pitch.E;
        }
    }
}
