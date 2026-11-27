package com.example.resonance.item;

import com.example.resonance.Resonance;
import com.example.resonance.blockentity.AcousticDeviceBlockEntity;
import com.example.resonance.component.DeviceState;
import com.example.resonance.registry.ModComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import com.example.resonance.block.PylonBlock;
import com.example.resonance.block.SpeakerBlock;

public class TuningWrenchItem extends Item {
    public TuningWrenchItem(int durability, ResourceKey<Item> key) {
        super(new Item.Properties().durability(durability).setId(key));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (player != null && player.isSecondaryUseActive()) {
            return rotateWithData(level, state, context);
        }

        return dismantle(level, pos, state);
    }

    private InteractionResult dismantle(Level level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof PylonBlock) && !(state.getBlock() instanceof SpeakerBlock)) {
            return InteractionResult.PASS;
        }

        DeviceState snapshot = null;
        BlockEntity entity = level.getBlockEntity(pos);
        if (entity instanceof AcousticDeviceBlockEntity device) {
            snapshot = device.snapshot();
        }

        ItemStack drop = new ItemStack(state.getBlock().asItem());
        if (snapshot != null && !snapshot.isEmpty()) {
            drop.set(ModComponents.DEVICE_STATE, snapshot);
        }

        level.removeBlock(pos, false);
        level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.4F);
        net.minecraft.world.level.block.Block.popResource(level, pos, drop);
        return InteractionResult.SUCCESS;
    }

    private InteractionResult rotateWithData(Level level, BlockState state, UseOnContext context) {
        if (!(state.getBlock() instanceof SpeakerBlock)) {
            return InteractionResult.PASS;
        }

        Direction facing = state.getValue(SpeakerBlock.FACING);
        Direction next = facing.getClockWise();
        String name = "tuning_wrench_" + facing.getName() + "_to_" + next.getName();
        ResourceKey<BlockTransformer> key = ResourceKey.create(
                Registries.BLOCK_TRANSFORMER,
                Identifier.fromNamespaceAndPath(Resonance.MOD_ID, name)
        );
        BlockTransformer transformer = level.registryAccess()
                .lookupOrThrow(Registries.BLOCK_TRANSFORMER)
                .getOptional(key)
                .orElse(null);
        if (transformer == null) {
            return InteractionResult.PASS;
        }
        return transformer.transformBlock(context);
    }
}
