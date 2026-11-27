package com.example.resonance.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record DeviceState(int pitch, double amplitude, int hits) {
    public static final Codec<DeviceState> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("pitch").forGetter(DeviceState::pitch),
                    Codec.DOUBLE.fieldOf("amplitude").forGetter(DeviceState::amplitude),
                    Codec.INT.fieldOf("hits").forGetter(DeviceState::hits)
            ).apply(instance, DeviceState::new)
    );

    public boolean isEmpty() {
        return pitch < 0;
    }
}
