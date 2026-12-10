package com.darkcosmos.client;

import com.darkcosmos.mind.SanityStage;
import com.darkcosmos.network.SyncMindPacket;

/** The local player's own state as last sent by the server. */
public final class ClientMind {
    private static float sanity = 100f;
    private static int insight = 0;
    private static boolean awakened = false;

    public static void apply(SyncMindPacket p) {
        sanity = p.sanity();
        insight = p.insight();
        awakened = p.awakened();
    }

    public static float sanity() { return sanity; }
    public static int insight() { return insight; }
    public static boolean awakened() { return awakened; }
    public static SanityStage stage() { return awakened ? SanityStage.of(sanity) : SanityStage.LUCID; }

    public static void reset() {
        sanity = 100f;
        insight = 0;
        awakened = false;
    }

    private ClientMind() {}
}
