package com.example.resonance.core;

import java.util.List;

public interface AcousticWorld {
    boolean isConductor(Pos pos);

    boolean isPylon(Pos pos);

    boolean isSpeaker(Pos pos);

    double attenuationAt(Pos pos);

    List<Pos> neighbors(Pos pos);
}
