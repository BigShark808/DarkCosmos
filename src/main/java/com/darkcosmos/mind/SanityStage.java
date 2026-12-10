package com.darkcosmos.mind;

public enum SanityStage {
    LUCID, UNEASY, FRAYING, UNMOORED;

    public static SanityStage of(float sanity) {
        if (sanity >= 70) return LUCID;
        if (sanity >= 40) return UNEASY;
        if (sanity >= 15) return FRAYING;
        return UNMOORED;
    }
}
