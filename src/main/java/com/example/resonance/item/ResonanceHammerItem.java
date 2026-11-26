package com.example.resonance.item;

import com.example.resonance.core.Pitch;
import com.example.resonance.util.AcousticFields;
import com.example.resonance.util.BlockPitch;
import com.example.resonance.util.SoundRingEmitter;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class ResonanceHammerItem extends Item {
    private static final int COOLDOWN_TICKS = 8;

    private final int amplitude;

    public ResonanceHammerItem(int amplitude, int durability, ResourceKey<Item> key) {
        super(new Item.Properties().durability(durability).setId(key));
        this.amplitude = amplitude;
    }

    public int amplitude() {
        return amplitude;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player != null && player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.PASS;
        }

        BlockPos pos = context.getClickedPos();
        Pitch pitch = BlockPitch.get(level.getBlockState(pos));

        if (level instanceof ServerLevel serverLevel) {
            AcousticFields.get(level).strike(pos.getX(), pos.getY(), pos.getZ(), pitch, amplitude);
            SoundRingEmitter.emit(serverLevel, pos, pitch, amplitude);
            level.playSound(
                    null,
                    pos,
                    SoundEvents.NOTE_BLOCK_HARP.value(),
                    SoundSource.BLOCKS,
                    1.0F,
                    pitch.pitchFactor()
            );
        }

        if (player != null) {
            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            if (!player.isCreative()) {
                stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
            }
        }

        return InteractionResult.SUCCESS;
    }
}
