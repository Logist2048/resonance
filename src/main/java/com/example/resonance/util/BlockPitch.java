package com.example.resonance.util;

import com.example.resonance.Resonance;
import com.example.resonance.core.Pitch;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

public final class BlockPitch {
    private static final Map<Pitch, TagKey<Block>> PITCH_TAGS = new EnumMap<>(Pitch.class);

    static {
        for (Pitch pitch : Pitch.values()) {
            Identifier id = Identifier.fromNamespaceAndPath(
                    Resonance.MOD_ID,
                    "pitch/" + pitch.name().toLowerCase(Locale.ROOT)
            );
            PITCH_TAGS.put(pitch, TagKey.create(Registries.BLOCK, id));
        }
    }

    private BlockPitch() {
    }

    public static Pitch get(BlockState state) {
        for (Pitch pitch : Pitch.values()) {
            if (is(state, PITCH_TAGS.get(pitch))) {
                return pitch;
            }
        }

        if (is(state, BlockTags.MINEABLE_WITH_AXE)
                || is(state, BlockTags.PLANKS)
                || is(state, BlockTags.LOGS)
                || is(state, BlockTags.BAMBOO_BLOCKS)
                || is(state, BlockTags.FENCE_GATES)) {
            return Pitch.C;
        }

        if (is(state, BlockTags.DIRT)
                || is(state, BlockTags.SAND)
                || is(state, BlockTags.MUD)
                || is(state, BlockTags.SNOW)
                || is(state, BlockTags.MINEABLE_WITH_SHOVEL)) {
            return Pitch.D;
        }

        if (is(state, BlockTags.MINEABLE_WITH_HOE)
                || is(state, BlockTags.LEAVES)
                || is(state, BlockTags.FLOWERS)
                || is(state, BlockTags.SMALL_FLOWERS)
                || is(state, BlockTags.CROPS)
                || is(state, BlockTags.SAPLINGS)
                || is(state, BlockTags.WOOL)) {
            return Pitch.A;
        }

        SoundType sound = state.getSoundType();
        if (is(state, BlockTags.CRYSTAL_SOUND_BLOCKS)
                || sound == SoundType.GLASS
                || sound == SoundType.AMETHYST
                || sound == SoundType.AMETHYST_CLUSTER
                || sound == SoundType.SMALL_AMETHYST_BUD
                || sound == SoundType.MEDIUM_AMETHYST_BUD
                || sound == SoundType.LARGE_AMETHYST_BUD) {
            return Pitch.G;
        }

        if (sound == SoundType.METAL
                || sound == SoundType.ANVIL
                || sound == SoundType.COPPER
                || sound == SoundType.COPPER_GRATE
                || sound == SoundType.COPPER_BULB
                || sound == SoundType.COPPER_GOLEM_STATUE) {
            return Pitch.F;
        }

        if (is(state, BlockTags.MINEABLE_WITH_PICKAXE)
                || sound == SoundType.STONE
                || sound == SoundType.DEEPSLATE
                || sound == SoundType.DEEPSLATE_BRICKS
                || sound == SoundType.DEEPSLATE_TILES
                || sound == SoundType.POLISHED_DEEPSLATE
                || sound == SoundType.TUFF
                || sound == SoundType.TUFF_BRICKS
                || sound == SoundType.POLISHED_TUFF
                || sound == SoundType.BASALT) {
            return Pitch.E;
        }

        return Pitch.E;
    }

    private static boolean is(BlockState state, TagKey<Block> tag) {
        return state.getBlock().builtInRegistryHolder().is(tag);
    }
}
