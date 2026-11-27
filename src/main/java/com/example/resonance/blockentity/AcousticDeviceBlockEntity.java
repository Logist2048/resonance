package com.example.resonance.blockentity;

import com.example.resonance.component.DeviceState;
import com.example.resonance.core.Pitch;
import com.example.resonance.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class AcousticDeviceBlockEntity extends BlockEntity {
    private int lastPitch = -1;
    private double lastAmplitude;
    private int hits;

    public AcousticDeviceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ACOUSTIC_DEVICE, pos, state);
    }

    public void record(Pitch pitch, double amplitude) {
        this.lastPitch = pitch.ordinal();
        this.lastAmplitude = amplitude;
        this.hits++;
        setChanged();
    }

    public DeviceState snapshot() {
        return new DeviceState(lastPitch, lastAmplitude, hits);
    }

    public void restore(DeviceState state) {
        if (state == null || state.isEmpty()) {
            return;
        }
        this.lastPitch = state.pitch();
        this.lastAmplitude = state.amplitude();
        this.hits = state.hits();
        setChanged();
    }

    public int lastPitch() {
        return lastPitch;
    }

    public double lastAmplitude() {
        return lastAmplitude;
    }

    public int hits() {
        return hits;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        lastPitch = input.getIntOr("last_pitch", -1);
        lastAmplitude = input.getDoubleOr("last_amplitude", 0.0D);
        hits = input.getIntOr("hits", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("last_pitch", lastPitch);
        output.putDouble("last_amplitude", lastAmplitude);
        output.putInt("hits", hits);
    }
}
