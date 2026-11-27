package com.example.resonance.util;

import com.example.resonance.block.PylonBlock;
import com.example.resonance.block.SpeakerBlock;
import com.example.resonance.block.WireBlock;
import com.example.resonance.core.AcousticWorld;
import com.example.resonance.core.Pos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public final class ServerAcousticWorld implements AcousticWorld {
    private static final double WIRE_ATTENUATION = 1.0D;
    private static final double PYLON_ATTENUATION = 0.5D;

    private final ServerLevel level;

    public ServerAcousticWorld(ServerLevel level) {
        this.level = level;
    }

    @Override
    public boolean isConductor(Pos pos) {
        return blockAt(pos) instanceof WireBlock;
    }

    @Override
    public boolean isPylon(Pos pos) {
        return blockAt(pos) instanceof PylonBlock;
    }

    @Override
    public boolean isSpeaker(Pos pos) {
        return blockAt(pos) instanceof SpeakerBlock;
    }

    @Override
    public double attenuationAt(Pos pos) {
        return isPylon(pos) ? PYLON_ATTENUATION : WIRE_ATTENUATION;
    }

    @Override
    public List<Pos> neighbors(Pos pos) {
        List<Pos> neighbors = new ArrayList<>(Direction.values().length);
        for (Direction direction : Direction.values()) {
            neighbors.add(pos.offset(direction.getStepX(), direction.getStepY(), direction.getStepZ()));
        }
        return neighbors;
    }

    public BlockState stateAt(Pos pos) {
        return level.getBlockState(toBlockPos(pos));
    }

    public static BlockPos toBlockPos(Pos pos) {
        return new BlockPos(pos.x(), pos.y(), pos.z());
    }

    private Object blockAt(Pos pos) {
        BlockState state = stateAt(pos);
        return state.getBlock();
    }
}
