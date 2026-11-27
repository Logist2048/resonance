package com.example.resonance.block;

import com.example.resonance.blockentity.AcousticDeviceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PylonBlock extends Block implements EntityBlock {
    public PylonBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AcousticDeviceBlockEntity(pos, state);
    }
}
