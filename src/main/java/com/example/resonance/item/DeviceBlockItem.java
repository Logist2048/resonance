package com.example.resonance.item;

import com.example.resonance.blockentity.AcousticDeviceBlockEntity;
import com.example.resonance.component.DeviceState;
import com.example.resonance.registry.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class DeviceBlockItem extends BlockItem {
    public DeviceBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext context) {
        ItemStack stack = context.getItemInHand();
        DeviceState state = stack.get(ModComponents.DEVICE_STATE);
        InteractionResult result = super.place(context);
        if (result.consumesAction() && state != null && !state.isEmpty()) {
            Level level = context.getLevel();
            BlockPos pos = context.replacingClickedOnBlock()
                    ? context.getClickedPos()
                    : context.getClickedPos().relative(context.getClickedFace());
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity instanceof AcousticDeviceBlockEntity device) {
                device.restore(state);
            }
        }
        return result;
    }
}
